import React from 'react';
import { AlertTriangle, ArrowRight } from 'lucide-react';
import {
  ActivityEntry,
  EmergencyAlert,
  LostFoundItem,
  NavModule,
  Skill,
  Student,
  UserSession,
} from '../types';

interface OverviewPanelProps {
  user: UserSession;
  students: Student[];
  lostFound: LostFoundItem[];
  skills: Skill[];
  alerts: EmergencyAlert[];
  activityLog: ActivityEntry[];
  onNavigate: (module: NavModule) => void;
}

export const OverviewPanel: React.FC<OverviewPanelProps> = ({
  user,
  students,
  lostFound,
  skills,
  alerts,
  activityLog,
  onNavigate,
}) => {
  const pendingLostFound = lostFound.filter((i) => i.status === 'PENDING').length;
  const highAlerts = alerts.filter((a) => a.priority === 'HIGH').length;

  return (
    <div className="space-y-8">
      {/* KPI Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
        <button
          type="button"
          onClick={() => onNavigate('students')}
          className="text-left bg-white border border-slate-200 rounded-xl p-5 hover:border-slate-300 transition-colors cursor-pointer"
        >
          <p className="text-xs font-medium text-slate-500">Registered Students</p>
          <p className="mt-2 text-3xl font-semibold text-slate-900 tabular-nums">{students.length}</p>
          <p className="mt-2 text-xs text-slate-500 flex items-center justify-between">
            <span>{user.role === 'ADMIN' ? 'Manage records' : 'Browse directory'}</span>
            <ArrowRight className="w-3.5 h-3.5 text-slate-400" />
          </p>
        </button>

        <button
          type="button"
          onClick={() => onNavigate('lost-found')}
          className="text-left bg-white border border-slate-200 rounded-xl p-5 hover:border-slate-300 transition-colors cursor-pointer"
        >
          <p className="text-xs font-medium text-slate-500">Pending Lost & Found</p>
          <p className="mt-2 text-3xl font-semibold text-slate-900 tabular-nums">{pendingLostFound}</p>
          <p className="mt-2 text-xs text-slate-500 flex items-center justify-between">
            <span className="tabular-nums">{lostFound.length} total reports</span>
            <ArrowRight className="w-3.5 h-3.5 text-slate-400" />
          </p>
        </button>

        <button
          type="button"
          onClick={() => onNavigate('skills')}
          className="text-left bg-white border border-slate-200 rounded-xl p-5 hover:border-slate-300 transition-colors cursor-pointer"
        >
          <p className="text-xs font-medium text-slate-500">Shared Peer Skills</p>
          <p className="mt-2 text-3xl font-semibold text-slate-900 tabular-nums">{skills.length}</p>
          <p className="mt-2 text-xs text-slate-500 flex items-center justify-between">
            <span>Technical & non-technical</span>
            <ArrowRight className="w-3.5 h-3.5 text-slate-400" />
          </p>
        </button>

        <button
          type="button"
          onClick={() => onNavigate('alerts')}
          className="text-left bg-white border border-slate-200 rounded-xl p-5 hover:border-slate-300 transition-colors cursor-pointer"
        >
          <p className="text-xs font-medium text-slate-500">High-Priority Alerts</p>
          <p className={`mt-2 text-3xl font-semibold tabular-nums ${highAlerts > 0 ? 'text-red-600' : 'text-slate-900'}`}>
            {highAlerts}
          </p>
          <p className="mt-2 text-xs text-slate-500 flex items-center justify-between">
            <span className="tabular-nums">{alerts.length} active notices</span>
            <ArrowRight className="w-3.5 h-3.5 text-slate-400" />
          </p>
        </button>
      </div>

      {/* Main Split: Active Alerts + Recent Activity */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <section className="lg:col-span-2 bg-white border border-slate-200 rounded-xl p-6 space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-semibold text-slate-900">Campus Emergency & Safety Alerts</h2>
            <button
              type="button"
              onClick={() => onNavigate('alerts')}
              className="text-xs font-medium text-blue-700 hover:underline whitespace-nowrap shrink-0 cursor-pointer"
            >
              View all alerts
            </button>
          </div>

          {alerts.length === 0 ? (
            <p className="text-sm text-slate-500 py-6">No active announcements.</p>
          ) : (
            <div className="space-y-3">
              {alerts.map((alert) => {
                const isHigh = alert.priority === 'HIGH';
                const isMed = alert.priority === 'MEDIUM';
                return (
                  <div
                    key={alert.alertId}
                    className={`rounded-lg p-4 border ${
                      isHigh
                        ? 'border-red-300 bg-red-50/70'
                        : isMed
                        ? 'border-amber-200 bg-amber-50/40'
                        : 'border-slate-200 bg-slate-50/60'
                    }`}
                  >
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <div className="flex items-center gap-2">
                        {isHigh && <AlertTriangle className="w-4 h-4 text-red-600 shrink-0" />}
                        <h3 className={`text-sm font-semibold ${isHigh ? 'text-red-900' : 'text-slate-900'}`}>
                          {alert.title}
                        </h3>
                      </div>
                      <div className="flex items-center gap-2 text-xs tabular-nums">
                        <span
                          className={`font-medium ${
                            isHigh ? 'text-red-700' : isMed ? 'text-amber-700' : 'text-slate-600'
                          }`}
                        >
                          {alert.priority === 'HIGH'
                            ? 'High Priority'
                            : alert.priority === 'MEDIUM'
                            ? 'Medium Priority'
                            : 'Low Priority'}
                        </span>
                        <span aria-hidden="true" className="text-slate-300">
                          ·
                        </span>
                        <span className="text-slate-500 font-mono">{alert.alertDate}</span>
                      </div>
                    </div>
                    <p className="mt-1.5 text-sm text-slate-600 leading-relaxed">{alert.description}</p>
                  </div>
                );
              })}
            </div>
          )}
        </section>

        <section className="bg-white border border-slate-200 rounded-xl p-6 space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-semibold text-slate-900">Recent Audit Log</h2>
            <button
              type="button"
              onClick={() => onNavigate('java-project')}
              className="text-xs font-medium text-blue-700 hover:underline whitespace-nowrap shrink-0 cursor-pointer"
            >
              Java source
            </button>
          </div>
          <div className="divide-y divide-slate-100">
            {activityLog.slice(0, 7).map((entry, idx) => (
              <div key={`${entry.timestamp}-${idx}`} className="py-2.5 first:pt-0 last:pb-0">
                <p className="text-sm text-slate-800">{entry.action}</p>
                <div className="mt-0.5 flex items-center gap-2 text-xs text-slate-500">
                  <span className="font-medium text-slate-600">{entry.actor}</span>
                  <span aria-hidden="true">·</span>
                  <span className="font-mono tabular-nums">{entry.timestamp}</span>
                </div>
              </div>
            ))}
          </div>
        </section>
      </div>
    </div>
  );
};
