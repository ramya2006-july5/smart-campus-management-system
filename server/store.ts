import crypto from 'crypto';
import fs from 'fs';
import path from 'path';

export type UserRole = 'ADMIN' | 'STUDENT';
export type ReportType = 'LOST' | 'FOUND';
export type ItemStatus = 'PENDING' | 'CLAIMED';
export type SkillCategory = 'TECHNICAL' | 'NON_TECHNICAL';
export type AlertPriority = 'HIGH' | 'MEDIUM' | 'LOW';

export interface UserRecord {
  userId: number;
  username: string;
  passwordHash: string;
  fullName: string;
  role: UserRole;
  linkedStudentId: string | null;
}

export interface StudentRecord {
  studentId: string;
  name: string;
  department: string;
  year: number;
  email: string;
  phoneNumber: string;
}

export interface LostFoundRecord {
  itemId: number;
  reportType: ReportType;
  itemName: string;
  description: string;
  location: string;
  reportedDate: string;
  contactInfo: string;
  status: ItemStatus;
  reportedByUserId: number | null;
}

export interface SkillRecord {
  skillId: number;
  skillName: string;
  category: SkillCategory;
  description: string;
  studentName: string;
  contactDetails: string;
  postedByUserId: number | null;
}

export interface AlertRecord {
  alertId: number;
  title: string;
  description: string;
  alertDate: string;
  priority: AlertPriority;
  createdByUserId: number | null;
}

export interface ActivityEntry {
  timestamp: string;
  actor: string;
  action: string;
}

export interface CampusDatabase {
  users: UserRecord[];
  students: StudentRecord[];
  lostFound: LostFoundRecord[];
  skills: SkillRecord[];
  alerts: AlertRecord[];
  activityLog: ActivityEntry[];
  counters: {
    userId: number;
    itemId: number;
    skillId: number;
    alertId: number;
  };
}

const DATA_DIR = path.resolve(process.cwd(), 'data');
const DB_FILE = path.join(DATA_DIR, 'smart_campus_db.json');

export function verifyPassword(plainPassword: string, storedHash: string): boolean {
  if (!plainPassword || !storedHash || !storedHash.includes(':')) {
    return false;
  }
  const [saltHex, expectedHash] = storedHash.split(':', 2);
  const actualHash = crypto
    .createHash('sha256')
    .update(`${saltHex}:${plainPassword}`)
    .digest('hex');

  const a = Buffer.from(expectedHash, 'utf8');
  const b = Buffer.from(actualHash, 'utf8');
  if (a.length !== b.length) return false;
  return crypto.timingSafeEqual(a, b);
}

function createInitialData(): CampusDatabase {
  return {
    users: [
      {
        userId: 1,
        username: 'admin',
        passwordHash:
          'a1b2c3d4e5f60718293a4b5c6d7e8f90:281e66a51f43debfd0ee80c0ebb6491a60a8fd701130f5ff0aad726ba2219964',
        fullName: 'Ramya A',
        role: 'ADMIN',
        linkedStudentId: null,
      },
      {
        userId: 2,
        username: 'student1',
        passwordHash:
          '11223344556677889900aabbccddeeff:dfc862006ea1e110f385689be3d1e513241fcf8e08e74d3489453dced6ecd317',
        fullName: 'Aarav Sharma',
        role: 'STUDENT',
        linkedStudentId: 'CS2024001',
      },
    ],
    students: [
      {
        studentId: 'CS2024001',
        name: 'Aarav Sharma',
        department: 'Computer Science',
        year: 3,
        email: 'aarav.sharma@campus.edu',
        phoneNumber: '+1-555-0101',
      },
      {
        studentId: 'EC2024014',
        name: 'Maya Lin',
        department: 'Electronics & Comm.',
        year: 2,
        email: 'maya.lin@campus.edu',
        phoneNumber: '+1-555-0102',
      },
      {
        studentId: 'ME2023008',
        name: 'Lucas Bennett',
        department: 'Mechanical Engineering',
        year: 4,
        email: 'lucas.bennett@campus.edu',
        phoneNumber: '+1-555-0103',
      },
      {
        studentId: 'BT2025019',
        name: 'Sofia Alvarez',
        department: 'Biotechnology',
        year: 1,
        email: 'sofia.alvarez@campus.edu',
        phoneNumber: '+1-555-0104',
      },
    ],
    lostFound: [
      {
        itemId: 1,
        reportType: 'LOST',
        itemName: 'TI-84 Plus Graphing Calculator',
        description: 'Black protective cover with CS2024001 sticker inside battery door.',
        location: 'Science Library Floor 2',
        reportedDate: '2026-11-28',
        contactInfo: 'aarav.sharma@campus.edu',
        status: 'PENDING',
        reportedByUserId: 2,
      },
      {
        itemId: 2,
        reportType: 'FOUND',
        itemName: 'Silver Hydro Flask 32oz',
        description: 'Found near Engineering Hall B lecture theatre 204 after morning seminar.',
        location: 'Engineering Hall B, Rm 204',
        reportedDate: '2026-11-29',
        contactInfo: 'campus.desk@campus.edu',
        status: 'PENDING',
        reportedByUserId: 1,
      },
      {
        itemId: 3,
        reportType: 'LOST',
        itemName: 'Blue Campus ID Lanyard & Keys',
        description: 'Includes brass dorm key and library access card.',
        location: 'Main Cafeteria Courtyard',
        reportedDate: '2026-11-25',
        contactInfo: 'maya.lin@campus.edu',
        status: 'CLAIMED',
        reportedByUserId: 2,
      },
    ],
    skills: [
      {
        skillId: 1,
        skillName: 'Java Swing & MySQL JDBC',
        category: 'TECHNICAL',
        description: '1-on-1 coaching on building desktop GUIs, DAO layers, and prepared statements.',
        studentName: 'Aarav Sharma',
        contactDetails: 'aarav.sharma@campus.edu',
        postedByUserId: 2,
      },
      {
        skillId: 2,
        skillName: 'CAD & SolidWorks Modeling',
        category: 'TECHNICAL',
        description: '3D assembly constraints, stress simulation basics, and drafting standards.',
        studentName: 'Lucas Bennett',
        contactDetails: 'lucas.bennett@campus.edu',
        postedByUserId: 2,
      },
      {
        skillId: 3,
        skillName: 'Technical Presentation & Public Speaking',
        category: 'NON_TECHNICAL',
        description: 'Slide structuring, vocal pacing, and capstone defense rehearsal sessions.',
        studentName: 'Maya Lin',
        contactDetails: 'maya.lin@campus.edu',
        postedByUserId: 2,
      },
      {
        skillId: 4,
        skillName: 'Academic LaTeX Typesetting',
        category: 'TECHNICAL',
        description: 'Formatting research papers, BibTeX citations, and equation layouts.',
        studentName: 'Sofia Alvarez',
        contactDetails: 'sofia.alvarez@campus.edu',
        postedByUserId: 2,
      },
    ],
    alerts: [
      {
        alertId: 1,
        title: 'North Gate Roadway Closure — Utility Repair',
        description: 'Emergency water main repair at North Gate. Use East Gate shuttle stop until 18:00 today.',
        alertDate: '2026-12-02',
        priority: 'HIGH',
        createdByUserId: 1,
      },
      {
        alertId: 2,
        title: 'Scheduled Campus Wi-Fi Maintenance',
        description: 'Academic Block C wireless access points will undergo firmware updates between 01:00 and 03:00.',
        alertDate: '2026-12-03',
        priority: 'MEDIUM',
        createdByUserId: 1,
      },
      {
        alertId: 3,
        title: 'Winter Library Extended Study Hours',
        description: 'Central Library remains open 24/7 through final exam week with ID card access.',
        alertDate: '2026-12-01',
        priority: 'LOW',
        createdByUserId: 1,
      },
    ],
    activityLog: [
      {
        timestamp: '2026-12-02 08:30:00',
        actor: 'admin',
        action: 'Initialized Smart Campus database with seed records',
      },
    ],
    counters: {
      userId: 2,
      itemId: 3,
      skillId: 4,
      alertId: 3,
    },
  };
}

export function loadDb(): CampusDatabase {
  if (!fs.existsSync(DATA_DIR)) {
    fs.mkdirSync(DATA_DIR, { recursive: true });
  }
  if (!fs.existsSync(DB_FILE)) {
    const initial = createInitialData();
    fs.writeFileSync(DB_FILE, JSON.stringify(initial, null, 2), 'utf8');
    return initial;
  }
  const raw = fs.readFileSync(DB_FILE, 'utf8');
  return JSON.parse(raw) as CampusDatabase;
}

export function saveDb(db: CampusDatabase): void {
  if (!fs.existsSync(DATA_DIR)) {
    fs.mkdirSync(DATA_DIR, { recursive: true });
  }
  fs.writeFileSync(DB_FILE, JSON.stringify(db, null, 2), 'utf8');
}

export function appendActivity(db: CampusDatabase, actor: string, action: string): void {
  const now = new Date().toISOString().replace('T', ' ').slice(0, 19);
  db.activityLog.unshift({ timestamp: now, actor, action });
  if (db.activityLog.length > 50) {
    db.activityLog = db.activityLog.slice(0, 50);
  }
}
