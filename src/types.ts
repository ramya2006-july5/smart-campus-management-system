export type UserRole = 'ADMIN' | 'STUDENT';

export interface UserSession {
  userId: number;
  username: string;
  fullName: string;
  role: UserRole;
  linkedStudentId: string | null;
}

export interface Student {
  studentId: string;
  name: string;
  department: string;
  year: number;
  email: string;
  phoneNumber: string;
}

export type ReportType = 'LOST' | 'FOUND';
export type ItemStatus = 'PENDING' | 'CLAIMED';

export interface LostFoundItem {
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

export type SkillCategory = 'TECHNICAL' | 'NON_TECHNICAL';

export interface Skill {
  skillId: number;
  skillName: string;
  category: SkillCategory;
  description: string;
  studentName: string;
  contactDetails: string;
  postedByUserId: number | null;
}

export type AlertPriority = 'HIGH' | 'MEDIUM' | 'LOW';

export interface EmergencyAlert {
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

export interface JavaProjectFile {
  path: string;
  content: string;
}

export type NavModule =
  | 'overview'
  | 'students'
  | 'lost-found'
  | 'skills'
  | 'alerts'
  | 'java-project';
