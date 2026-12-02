import {
  ActivityEntry,
  AlertPriority,
  EmergencyAlert,
  ItemStatus,
  JavaProjectFile,
  LostFoundItem,
  ReportType,
  Skill,
  SkillCategory,
  Student,
  UserSession,
} from './types';

let authToken: string | null = sessionStorage.getItem('sc_token');

export function setAuthToken(token: string | null): void {
  authToken = token;
  if (token) {
    sessionStorage.setItem('sc_token', token);
  } else {
    sessionStorage.removeItem('sc_token');
  }
}

export function getAuthToken(): string | null {
  return authToken;
}

async function request<T>(url: string, options: RequestInit = {}): Promise<T> {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string> | undefined),
  };
  if (authToken) {
    headers.Authorization = `Bearer ${authToken}`;
  }

  const res = await fetch(url, { ...options, headers });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error((data as { error?: string }).error || `Request failed (${res.status})`);
  }
  return data as T;
}

export const api = {
  login: (username: string, password: string) =>
    request<{ token: string; user: UserSession }>('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    }),

  logout: () =>
    request<{ ok: boolean }>('/api/auth/logout', { method: 'POST' }),

  getStudents: (q = '') =>
    request<Student[]>(`/api/students${q ? `?q=${encodeURIComponent(q)}` : ''}`),

  addStudent: (student: Student) =>
    request<Student>('/api/students', {
      method: 'POST',
      body: JSON.stringify(student),
    }),

  updateStudent: (studentId: string, student: Omit<Student, 'studentId'>) =>
    request<Student>(`/api/students/${encodeURIComponent(studentId)}`, {
      method: 'PUT',
      body: JSON.stringify(student),
    }),

  deleteStudent: (studentId: string) =>
    request<{ ok: boolean }>(`/api/students/${encodeURIComponent(studentId)}`, {
      method: 'DELETE',
    }),

  getLostFound: (q = '') =>
    request<LostFoundItem[]>(`/api/lost-found${q ? `?q=${encodeURIComponent(q)}` : ''}`),

  reportLostFound: (payload: {
    reportType: ReportType;
    itemName: string;
    description: string;
    location: string;
    reportedDate: string;
    contactInfo: string;
  }) =>
    request<LostFoundItem>('/api/lost-found', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  updateLostFoundStatus: (itemId: number, status: ItemStatus) =>
    request<LostFoundItem>(`/api/lost-found/${itemId}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    }),

  deleteLostFound: (itemId: number) =>
    request<{ ok: boolean }>(`/api/lost-found/${itemId}`, { method: 'DELETE' }),

  getSkills: (q = '') =>
    request<Skill[]>(`/api/skills${q ? `?q=${encodeURIComponent(q)}` : ''}`),

  postSkill: (payload: {
    skillName: string;
    category: SkillCategory;
    description: string;
    studentName: string;
    contactDetails: string;
  }) =>
    request<Skill>('/api/skills', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  deleteSkill: (skillId: number) =>
    request<{ ok: boolean }>(`/api/skills/${skillId}`, { method: 'DELETE' }),

  getAlerts: (q = '') =>
    request<EmergencyAlert[]>(`/api/alerts${q ? `?q=${encodeURIComponent(q)}` : ''}`),

  createAlert: (payload: {
    title: string;
    description: string;
    alertDate: string;
    priority: AlertPriority;
  }) =>
    request<EmergencyAlert>('/api/alerts', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  deleteAlert: (alertId: number) =>
    request<{ ok: boolean }>(`/api/alerts/${alertId}`, { method: 'DELETE' }),

  getActivityLog: () => request<ActivityEntry[]>('/api/activity-log'),

  getJavaProjectFiles: () => request<JavaProjectFile[]>('/api/java-project/files'),
};
