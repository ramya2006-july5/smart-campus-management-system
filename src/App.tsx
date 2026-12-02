/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { useCallback, useEffect, useState } from 'react';
import {
  AlertTriangle,
  Code2,
  GraduationCap,
  LayoutDashboard,
  Lightbulb,
  LogOut,
  Menu,
  PackageSearch,
  User,
  X,
} from 'lucide-react';
import { api, getAuthToken, setAuthToken } from './api';
import { EmergencyAlertsPanel } from './components/EmergencyAlertsPanel';
import { JavaProjectPanel } from './components/JavaProjectPanel';
import { LoginView } from './components/LoginView';
import { LostFoundPanel } from './components/LostFoundPanel';
import { OverviewPanel } from './components/OverviewPanel';
import { SkillSharingPanel } from './components/SkillSharingPanel';
import { StudentPanel } from './components/StudentPanel';
import {
  ActivityEntry,
  EmergencyAlert,
  LostFoundItem,
  NavModule,
  Skill,
  Student,
  UserSession,
} from './types';

function loadStoredUser(): UserSession | null {
  try {
    const raw = sessionStorage.getItem('sc_user');
    return raw ? (JSON.parse(raw) as UserSession) : null;
  } catch {
    return null;
  }
}

const MODULE_TITLES: Record<NavModule, string> = {
  overview: 'Dashboard Overview',
  students: 'Student Management',
  'lost-found': 'Lost & Found',
  skills: 'Skill Sharing',
  alerts: 'Emergency Alerts',
  'java-project': 'Java Swing & MySQL Source',
};

export default function App() {
  const [user, setUser] = useState<UserSession | null>(() =>
    getAuthToken() ? loadStoredUser() : null
  );
  const [activeModule, setActiveModule] = useState<NavModule>('overview');
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const [students, setStudents] = useState<Student[]>([]);
  const [lostFound, setLostFound] = useState<LostFoundItem[]>([]);
  const [skills, setSkills] = useState<Skill[]>([]);
  const [alerts, setAlerts] = useState<EmergencyAlert[]>([]);
  const [activityLog, setActivityLog] = useState<ActivityEntry[]>([]);
  const [loadingData, setLoadingData] = useState(false);
  const [loadError, setLoadError] = useState<string | null>(null);

  const handleLogout = useCallback(async () => {
    try {
      if (getAuthToken()) {
        await api.logout();
      }
    } catch {
      // Ignore network errors during logout
    }
    setAuthToken(null);
    sessionStorage.removeItem('sc_user');
    setUser(null);
    setActiveModule('overview');
  }, []);

  const refreshAllData = useCallback(async () => {
    if (!getAuthToken()) return;
    setLoadingData(true);
    setLoadError(null);
    try {
      const [st, lf, sk, al, log] = await Promise.all([
        api.getStudents(),
        api.getLostFound(),
        api.getSkills(),
        api.getAlerts(),
        api.getActivityLog(),
      ]);
      setStudents(st);
      setLostFound(lf);
      setSkills(sk);
      setAlerts(al);
      setActivityLog(log);
    } catch (err) {
      const msg = err instanceof Error ? err.message : 'Unable to load campus data.';
      if (msg.toLowerCase().includes('session') || msg.toLowerCase().includes('authentication')) {
        await handleLogout();
      } else {
        setLoadError(msg);
      }
    } finally {
      setLoadingData(false);
    }
  }, [handleLogout]);

  useEffect(() => {
    if (user) {
      refreshAllData();
    }
  }, [user, refreshAllData]);

  const handleLoginSuccess = (token: string, loggedUser: UserSession) => {
    setAuthToken(token);
    sessionStorage.setItem('sc_user', JSON.stringify(loggedUser));
    setUser(loggedUser);
  };

  if (!user) {
    return <LoginView onLoginSuccess={handleLoginSuccess} />;
  }

  const navItems: Array<{
    id: NavModule;
    label: string;
    icon: typeof LayoutDashboard;
  }> = [
    { id: 'overview', label: 'Overview', icon: LayoutDashboard },
    {
      id: 'students',
      label: user.role === 'ADMIN' ? 'Students' : 'Student Directory',
      icon: GraduationCap,
    },
    { id: 'lost-found', label: 'Lost & Found', icon: PackageSearch },
    { id: 'skills', label: 'Skill Sharing', icon: Lightbulb },
    { id: 'alerts', label: 'Emergency Alerts', icon: AlertTriangle },
    { id: 'java-project', label: 'Java & SQL Code', icon: Code2 },
  ];

  const selectModule = (mod: NavModule) => {
    setActiveModule(mod);
    setMobileMenuOpen(false);
  };

  return (
    <div className="min-h-screen bg-slate-50 flex">
      {/* Mobile Sidebar Backdrop */}
      {mobileMenuOpen && (
        <div
          className="fixed inset-0 z-30 bg-slate-950/40 lg:hidden"
          onClick={() => setMobileMenuOpen(false)}
        />
      )}

      {/* Left Sidebar Navigation */}
      <aside
        className={`fixed inset-y-0 left-0 z-40 w-[260px] bg-slate-900 text-slate-200 flex flex-col justify-between p-4 transition-transform duration-150 lg:static lg:translate-x-0 ${
          mobileMenuOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="space-y-6">
          <div className="flex items-center justify-between px-2 pt-1">
            <span className="text-lg font-bold tracking-tight text-white whitespace-nowrap">
              SmartCampus
            </span>
            <button
              type="button"
              onClick={() => setMobileMenuOpen(false)}
              className="lg:hidden p-1 text-slate-400 hover:text-white cursor-pointer"
              aria-label="Close navigation"
            >
              <X className="w-5 h-5" />
            </button>
          </div>

          <nav className="space-y-1" aria-label="Main navigation">
            {navItems.map((item) => {
              const Icon = item.icon;
              const isActive = activeModule === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => selectModule(item.id)}
                  className={`w-full flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
                    isActive
                      ? 'bg-slate-800 text-white'
                      : 'text-slate-300 hover:bg-slate-800/60 hover:text-white'
                  }`}
                >
                  <Icon className="w-4 h-4 shrink-0" />
                  <span>{item.label}</span>
                </button>
              );
            })}
          </nav>
        </div>

        <div className="pt-4 border-t border-slate-800 space-y-3">
          <div className="flex items-center gap-3 px-2">
            <div className="w-9 h-9 rounded-full bg-slate-800 border border-slate-700 flex items-center justify-center text-slate-300 shrink-0">
              <User className="w-4 h-4" aria-hidden="true" />
            </div>
            <div className="min-w-0">
              <p className="text-sm font-medium text-white truncate">
                {user.role === 'ADMIN' && user.fullName === 'Dr. Elena Vance' ? 'Ramya A' : user.fullName}
              </p>
              <p className="text-xs text-slate-400">
                {user.role === 'ADMIN' ? 'Administrator' : 'Student'}
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={handleLogout}
            className="w-full flex items-center gap-2.5 px-3 py-2 rounded-lg text-sm font-medium text-red-300 hover:bg-slate-800 hover:text-red-200 transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            <LogOut className="w-4 h-4 shrink-0" />
            <span>Logout</span>
          </button>
        </div>
      </aside>

      {/* Main Content Area */}
      <div className="flex-1 min-w-0 flex flex-col">
        {/* Top Bar Contract: Breadcrumb on left, 1 primary action on right */}
        <header className="h-16 bg-white border-b border-slate-200 px-6 flex items-center justify-between gap-8 sticky top-0 z-20">
          <div className="flex items-center gap-3 min-w-0">
            <button
              type="button"
              onClick={() => setMobileMenuOpen(true)}
              className="lg:hidden p-2 -ml-2 text-slate-600 hover:text-slate-900 cursor-pointer"
              aria-label="Open navigation"
            >
              <Menu className="w-5 h-5" />
            </button>
            <div className="flex items-center gap-2 text-sm min-w-0">
              <span className="text-slate-500 whitespace-nowrap">Smart Campus</span>
              <span aria-hidden="true" className="text-slate-300">
                /
              </span>
              <span className="font-semibold text-slate-900 truncate">
                {MODULE_TITLES[activeModule]}
              </span>
            </div>
          </div>

          <button
            type="button"
            onClick={() => selectModule('java-project')}
            className="px-4 py-2 text-xs font-medium text-white bg-blue-700 hover:bg-blue-800 rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            Download Java Project
          </button>
        </header>

        <main className="flex-1 p-6 max-w-7xl w-full mx-auto">
          {loadError && (
            <div className="mb-6 p-4 rounded-lg border border-red-200 bg-red-50 text-sm text-red-700 flex items-center justify-between gap-4">
              <span>{loadError}</span>
              <button
                type="button"
                onClick={refreshAllData}
                className="text-xs font-semibold underline shrink-0 cursor-pointer"
              >
                Retry
              </button>
            </div>
          )}

          {loadingData && students.length === 0 ? (
            <div className="bg-white border border-slate-200 rounded-xl p-10 text-sm text-slate-500">
              Loading campus workspace...
            </div>
          ) : (
            <>
              {activeModule === 'overview' && (
                <OverviewPanel
                  user={user}
                  students={students}
                  lostFound={lostFound}
                  skills={skills}
                  alerts={alerts}
                  activityLog={activityLog}
                  onNavigate={selectModule}
                />
              )}
              {activeModule === 'students' && (
                <StudentPanel user={user} students={students} onRefresh={refreshAllData} />
              )}
              {activeModule === 'lost-found' && (
                <LostFoundPanel user={user} items={lostFound} onRefresh={refreshAllData} />
              )}
              {activeModule === 'skills' && (
                <SkillSharingPanel user={user} skills={skills} onRefresh={refreshAllData} />
              )}
              {activeModule === 'alerts' && (
                <EmergencyAlertsPanel user={user} alerts={alerts} onRefresh={refreshAllData} />
              )}
              {activeModule === 'java-project' && <JavaProjectPanel />}
            </>
          )}
        </main>
      </div>
    </div>
  );
}
