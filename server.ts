import crypto from 'crypto';
import dotenv from 'dotenv';
import express, { NextFunction, Request, Response } from 'express';
import fs from 'fs';
import path from 'path';
import { createServer as createViteServer } from 'vite';
import {
  AlertPriority,
  appendActivity,
  ItemStatus,
  loadDb,
  ReportType,
  saveDb,
  SkillCategory,
  UserRecord,
  verifyPassword,
} from './server/store.ts';
import { buildZipBuffer } from './server/zip.ts';

dotenv.config();

const PORT = Number(process.env.PORT) || 3000;
const SESSION_SECRET = process.env.SESSION_SECRET || crypto.randomBytes(32).toString('hex');
const JAVA_ROOT = path.resolve(process.cwd(), 'smart-campus-java');

interface SessionPayload {
  userId: number;
  username: string;
  fullName: string;
  role: 'ADMIN' | 'STUDENT';
  linkedStudentId: string | null;
  exp: number;
}

interface AuthedRequest extends Request {
  user?: SessionPayload;
}

function signToken(payload: SessionPayload): string {
  const data = Buffer.from(JSON.stringify(payload), 'utf8').toString('base64url');
  const sig = crypto.createHmac('sha256', SESSION_SECRET).update(data).digest('base64url');
  return `${data}.${sig}`;
}

function verifyToken(token: string): SessionPayload | null {
  const parts = token.split('.');
  if (parts.length !== 2) return null;
  const [data, sig] = parts;
  const expected = crypto.createHmac('sha256', SESSION_SECRET).update(data).digest('base64url');
  const a = Buffer.from(sig, 'utf8');
  const b = Buffer.from(expected, 'utf8');
  if (a.length !== b.length || !crypto.timingSafeEqual(a, b)) return null;
  try {
    const parsed = JSON.parse(Buffer.from(data, 'base64url').toString('utf8')) as SessionPayload;
    if (parsed.exp < Date.now()) return null;
    return parsed;
  } catch {
    return null;
  }
}

function requireAuth(req: AuthedRequest, res: Response, next: NextFunction): void {
  const auth = req.headers.authorization;
  if (!auth || !auth.startsWith('Bearer ')) {
    res.status(401).json({ error: 'Authentication required.' });
    return;
  }
  const payload = verifyToken(auth.slice(7));
  if (!payload) {
    res.status(401).json({ error: 'Session expired or invalid. Please sign in again.' });
    return;
  }
  req.user = payload;
  next();
}

function requireAdmin(req: AuthedRequest, res: Response, next: NextFunction): void {
  if (!req.user || req.user.role !== 'ADMIN') {
    res.status(403).json({ error: 'Administrator access required for this action.' });
    return;
  }
  next();
}

function collectJavaFiles(dir: string, base: string): Array<{ path: string; content: string }> {
  if (!fs.existsSync(dir)) return [];
  const entries = fs.readdirSync(dir, { withFileTypes: true });
  const results: Array<{ path: string; content: string }> = [];
  for (const entry of entries) {
    const full = path.join(dir, entry.name);
    const rel = path.relative(base, full).replace(/\\/g, '/');
    if (entry.isDirectory()) {
      results.push(...collectJavaFiles(full, base));
    } else {
      results.push({ path: rel, content: fs.readFileSync(full, 'utf8') });
    }
  }
  return results.sort((a, b) => a.path.localeCompare(b.path));
}

const EMAIL_RE = /^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
const PHONE_RE = /^[0-9+\-()\s]{7,20}$/;
const STUDENT_ID_RE = /^[A-Za-z0-9-]{3,20}$/;

async function startServer() {
  const app = express();
  app.use(express.json());

  // --- Auth Routes ---
  app.post('/api/auth/login', (req: Request, res: Response) => {
    const username = String(req.body?.username ?? '').trim();
    const password = String(req.body?.password ?? '');
    if (!username || !password) {
      res.status(400).json({ error: 'Username and password are required.' });
      return;
    }

    const db = loadDb();
    const user: UserRecord | undefined = db.users.find((u) => u.username === username);
    if (!user || !verifyPassword(password, user.passwordHash)) {
      res.status(401).json({ error: 'Invalid username or password.' });
      return;
    }

    appendActivity(db, user.username, `Logged in as ${user.role}`);
    saveDb(db);

    const session: SessionPayload = {
      userId: user.userId,
      username: user.username,
      fullName: user.fullName,
      role: user.role,
      linkedStudentId: user.linkedStudentId,
      exp: Date.now() + 1000 * 60 * 60 * 12,
    };

    res.json({
      token: signToken(session),
      user: {
        userId: user.userId,
        username: user.username,
        fullName: user.fullName,
        role: user.role,
        linkedStudentId: user.linkedStudentId,
      },
    });
  });

  app.post('/api/auth/logout', requireAuth, (req: AuthedRequest, res: Response) => {
    const db = loadDb();
    appendActivity(db, req.user!.username, 'Logged out');
    saveDb(db);
    res.json({ ok: true });
  });

  // --- Student Management Routes ---
  app.get('/api/students', requireAuth, (req: AuthedRequest, res: Response) => {
    const q = String(req.query.q ?? '').trim().toLowerCase();
    const db = loadDb();
    const students = q
      ? db.students.filter(
          (s) =>
            s.studentId.toLowerCase().includes(q) ||
            s.name.toLowerCase().includes(q) ||
            s.department.toLowerCase().includes(q)
        )
      : db.students;
    res.json(students);
  });

  app.post('/api/students', requireAuth, requireAdmin, (req: AuthedRequest, res: Response) => {
    const studentId = String(req.body?.studentId ?? '').trim();
    const name = String(req.body?.name ?? '').trim();
    const department = String(req.body?.department ?? '').trim();
    const year = Number(req.body?.year);
    const email = String(req.body?.email ?? '').trim();
    const phoneNumber = String(req.body?.phoneNumber ?? '').trim();

    if (!STUDENT_ID_RE.test(studentId)) {
      res.status(400).json({ error: 'Student ID must be 3-20 alphanumeric characters.' });
      return;
    }
    if (!name || !department) {
      res.status(400).json({ error: 'Student Name and Department are required.' });
      return;
    }
    if (!Number.isInteger(year) || year < 1 || year > 6) {
      res.status(400).json({ error: 'Academic Year must be between 1 and 6.' });
      return;
    }
    if (!EMAIL_RE.test(email)) {
      res.status(400).json({ error: 'Enter a valid email address.' });
      return;
    }
    if (!PHONE_RE.test(phoneNumber)) {
      res.status(400).json({ error: 'Enter a valid phone number (7-20 characters).' });
      return;
    }

    const db = loadDb();
    if (db.students.some((s) => s.studentId.toLowerCase() === studentId.toLowerCase())) {
      res.status(409).json({ error: `Student ID ${studentId} already exists.` });
      return;
    }
    if (db.students.some((s) => s.email.toLowerCase() === email.toLowerCase())) {
      res.status(409).json({ error: `Email ${email} is already registered.` });
      return;
    }

    const created = { studentId, name, department, year, email, phoneNumber };
    db.students.push(created);
    appendActivity(db, req.user!.username, `Registered student ${studentId}`);
    saveDb(db);
    res.status(201).json(created);
  });

  app.put('/api/students/:studentId', requireAuth, requireAdmin, (req: AuthedRequest, res: Response) => {
    const studentId = String(req.params.studentId);
    const name = String(req.body?.name ?? '').trim();
    const department = String(req.body?.department ?? '').trim();
    const year = Number(req.body?.year);
    const email = String(req.body?.email ?? '').trim();
    const phoneNumber = String(req.body?.phoneNumber ?? '').trim();

    if (!name || !department || !EMAIL_RE.test(email) || !PHONE_RE.test(phoneNumber) || year < 1 || year > 6) {
      res.status(400).json({ error: 'Please provide valid student details.' });
      return;
    }

    const db = loadDb();
    const idx = db.students.findIndex((s) => s.studentId === studentId);
    if (idx === -1) {
      res.status(404).json({ error: 'Student not found.' });
      return;
    }
    if (db.students.some((s, i) => i !== idx && s.email.toLowerCase() === email.toLowerCase())) {
      res.status(409).json({ error: 'Another student already uses this email.' });
      return;
    }

    db.students[idx] = { studentId, name, department, year, email, phoneNumber };
    appendActivity(db, req.user!.username, `Updated student ${studentId}`);
    saveDb(db);
    res.json(db.students[idx]);
  });

  app.delete('/api/students/:studentId', requireAuth, requireAdmin, (req: AuthedRequest, res: Response) => {
    const studentId = String(req.params.studentId);
    const db = loadDb();
    const before = db.students.length;
    db.students = db.students.filter((s) => s.studentId !== studentId);
    if (db.students.length === before) {
      res.status(404).json({ error: 'Student not found.' });
      return;
    }
    appendActivity(db, req.user!.username, `Deleted student ${studentId}`);
    saveDb(db);
    res.json({ ok: true });
  });

  // --- Lost & Found Routes ---
  app.get('/api/lost-found', requireAuth, (req: AuthedRequest, res: Response) => {
    const q = String(req.query.q ?? '').trim().toLowerCase();
    const db = loadDb();
    const items = q
      ? db.lostFound.filter(
          (item) =>
            item.itemName.toLowerCase().includes(q) ||
            item.description.toLowerCase().includes(q) ||
            item.location.toLowerCase().includes(q)
        )
      : db.lostFound;
    res.json([...items].sort((a, b) => b.reportedDate.localeCompare(a.reportedDate) || b.itemId - a.itemId));
  });

  app.post('/api/lost-found', requireAuth, (req: AuthedRequest, res: Response) => {
    const reportType = req.body?.reportType as ReportType;
    const itemName = String(req.body?.itemName ?? '').trim();
    const description = String(req.body?.description ?? '').trim();
    const location = String(req.body?.location ?? '').trim();
    const reportedDate = String(req.body?.reportedDate ?? '').trim() || new Date().toISOString().slice(0, 10);
    const contactInfo = String(req.body?.contactInfo ?? '').trim();

    if (reportType !== 'LOST' && reportType !== 'FOUND') {
      res.status(400).json({ error: 'Report type must be LOST or FOUND.' });
      return;
    }
    if (!itemName || !description || !location || !contactInfo) {
      res.status(400).json({ error: 'All item fields are required.' });
      return;
    }

    const db = loadDb();
    db.counters.itemId += 1;
    const created = {
      itemId: db.counters.itemId,
      reportType,
      itemName,
      description,
      location,
      reportedDate,
      contactInfo,
      status: 'PENDING' as ItemStatus,
      reportedByUserId: req.user!.userId,
    };
    db.lostFound.unshift(created);
    appendActivity(db, req.user!.username, `Reported ${reportType} item: ${itemName}`);
    saveDb(db);
    res.status(201).json(created);
  });

  app.patch('/api/lost-found/:itemId/status', requireAuth, requireAdmin, (req: AuthedRequest, res: Response) => {
    const itemId = Number(req.params.itemId);
    const status = req.body?.status as ItemStatus;
    if (status !== 'PENDING' && status !== 'CLAIMED') {
      res.status(400).json({ error: 'Status must be PENDING or CLAIMED.' });
      return;
    }
    const db = loadDb();
    const item = db.lostFound.find((i) => i.itemId === itemId);
    if (!item) {
      res.status(404).json({ error: 'Lost & Found item not found.' });
      return;
    }
    item.status = status;
    appendActivity(db, req.user!.username, `Marked item #${itemId} as ${status}`);
    saveDb(db);
    res.json(item);
  });

  app.delete('/api/lost-found/:itemId', requireAuth, requireAdmin, (req: AuthedRequest, res: Response) => {
    const itemId = Number(req.params.itemId);
    const db = loadDb();
    const before = db.lostFound.length;
    db.lostFound = db.lostFound.filter((i) => i.itemId !== itemId);
    if (db.lostFound.length === before) {
      res.status(404).json({ error: 'Lost & Found item not found.' });
      return;
    }
    appendActivity(db, req.user!.username, `Deleted Lost & Found item #${itemId}`);
    saveDb(db);
    res.json({ ok: true });
  });

  // --- Skill Sharing Routes ---
  app.get('/api/skills', requireAuth, (req: AuthedRequest, res: Response) => {
    const q = String(req.query.q ?? '').trim().toLowerCase();
    const db = loadDb();
    const skills = q
      ? db.skills.filter(
          (s) =>
            s.skillName.toLowerCase().includes(q) ||
            s.description.toLowerCase().includes(q) ||
            s.studentName.toLowerCase().includes(q)
        )
      : db.skills;
    res.json([...skills].sort((a, b) => b.skillId - a.skillId));
  });

  app.post('/api/skills', requireAuth, (req: AuthedRequest, res: Response) => {
    const skillName = String(req.body?.skillName ?? '').trim();
    const category = (req.body?.category as SkillCategory) || 'TECHNICAL';
    const description = String(req.body?.description ?? '').trim();
    const studentName = String(req.body?.studentName ?? '').trim();
    const contactDetails = String(req.body?.contactDetails ?? '').trim();

    if (category !== 'TECHNICAL' && category !== 'NON_TECHNICAL') {
      res.status(400).json({ error: 'Invalid skill category.' });
      return;
    }
    if (!skillName || !description || !studentName || !contactDetails) {
      res.status(400).json({ error: 'All skill sharing fields are required.' });
      return;
    }

    const db = loadDb();
    db.counters.skillId += 1;
    const created = {
      skillId: db.counters.skillId,
      skillName,
      category,
      description,
      studentName,
      contactDetails,
      postedByUserId: req.user!.userId,
    };
    db.skills.unshift(created);
    appendActivity(db, req.user!.username, `Shared skill: ${skillName}`);
    saveDb(db);
    res.status(201).json(created);
  });

  app.delete('/api/skills/:skillId', requireAuth, (req: AuthedRequest, res: Response) => {
    const skillId = Number(req.params.skillId);
    const db = loadDb();
    const target = db.skills.find((s) => s.skillId === skillId);
    if (!target) {
      res.status(404).json({ error: 'Skill entry not found.' });
      return;
    }
    if (req.user!.role !== 'ADMIN' && target.postedByUserId !== req.user!.userId) {
      res.status(403).json({ error: 'Only admins or the author can delete this skill.' });
      return;
    }
    db.skills = db.skills.filter((s) => s.skillId !== skillId);
    appendActivity(db, req.user!.username, `Removed skill #${skillId}`);
    saveDb(db);
    res.json({ ok: true });
  });

  // --- Emergency Alerts Routes ---
  app.get('/api/alerts', requireAuth, (req: AuthedRequest, res: Response) => {
    const q = String(req.query.q ?? '').trim().toLowerCase();
    const db = loadDb();
    const order: Record<AlertPriority, number> = { HIGH: 0, MEDIUM: 1, LOW: 2 };
    const filtered = q
      ? db.alerts.filter(
          (a) => a.title.toLowerCase().includes(q) || a.description.toLowerCase().includes(q)
        )
      : db.alerts;
    res.json(
      [...filtered].sort(
        (a, b) =>
          order[a.priority] - order[b.priority] ||
          b.alertDate.localeCompare(a.alertDate) ||
          b.alertId - a.alertId
      )
    );
  });

  app.post('/api/alerts', requireAuth, requireAdmin, (req: AuthedRequest, res: Response) => {
    const title = String(req.body?.title ?? '').trim();
    const description = String(req.body?.description ?? '').trim();
    const alertDate = String(req.body?.alertDate ?? '').trim() || new Date().toISOString().slice(0, 10);
    const priority = req.body?.priority as AlertPriority;

    if (!title || !description) {
      res.status(400).json({ error: 'Alert title and description are required.' });
      return;
    }
    if (priority !== 'HIGH' && priority !== 'MEDIUM' && priority !== 'LOW') {
      res.status(400).json({ error: 'Priority must be HIGH, MEDIUM, or LOW.' });
      return;
    }

    const db = loadDb();
    db.counters.alertId += 1;
    const created = {
      alertId: db.counters.alertId,
      title,
      description,
      alertDate,
      priority,
      createdByUserId: req.user!.userId,
    };
    db.alerts.unshift(created);
    appendActivity(db, req.user!.username, `Published ${priority} alert: ${title}`);
    saveDb(db);
    res.status(201).json(created);
  });

  app.delete('/api/alerts/:alertId', requireAuth, requireAdmin, (req: AuthedRequest, res: Response) => {
    const alertId = Number(req.params.alertId);
    const db = loadDb();
    const before = db.alerts.length;
    db.alerts = db.alerts.filter((a) => a.alertId !== alertId);
    if (db.alerts.length === before) {
      res.status(404).json({ error: 'Alert not found.' });
      return;
    }
    appendActivity(db, req.user!.username, `Deleted alert #${alertId}`);
    saveDb(db);
    res.json({ ok: true });
  });

  app.get('/api/activity-log', requireAuth, (req: AuthedRequest, res: Response) => {
    const db = loadDb();
    res.json(db.activityLog);
  });

  // --- Java Swing + MySQL Project Explorer & ZIP Export ---
  app.get('/api/java-project/files', requireAuth, (_req: AuthedRequest, res: Response) => {
    const files = collectJavaFiles(JAVA_ROOT, JAVA_ROOT);
    res.json(files);
  });

  app.get('/api/java-project/download', (_req: Request, res: Response) => {
    const files = collectJavaFiles(JAVA_ROOT, JAVA_ROOT);
    const zipBuffer = buildZipBuffer(
      files.map((f) => ({
        name: `smart-campus-java/${f.path}`,
        content: Buffer.from(f.content, 'utf8'),
      }))
    );
    res.setHeader('Content-Type', 'application/zip');
    res.setHeader('Content-Disposition', 'attachment; filename="smart-campus-java.zip"');
    res.send(zipBuffer);
  });

  // --- Vite Dev Middleware / Production Static Serving ---
  if (process.env.NODE_ENV !== 'production') {
    const vite = await createViteServer({
      server: { middlewareMode: true },
      appType: 'spa',
    });
    app.use(vite.middlewares);
  } else {
    const distDir = path.resolve(process.cwd(), 'dist');
    app.use(express.static(distDir));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(distDir, 'index.html'));
    });
  }

  app.listen(PORT, '0.0.0.0', () => {
    console.log(`Smart Campus server running on http://0.0.0.0:${PORT}`);
  });
}

startServer();
