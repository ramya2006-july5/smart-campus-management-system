import React, { useState } from 'react';
import { AlertTriangle, Bell, Search, Trash2 } from 'lucide-react';
import { api } from '../api';
import { AlertPriority, EmergencyAlert, UserSession } from '../types';

interface EmergencyAlertsPanelProps {
  user: UserSession;
  alerts: EmergencyAlert[];
  onRefresh: () => Promise<void>;
}

export const EmergencyAlertsPanel: React.FC<EmergencyAlertsPanelProps> = ({
  user,
  alerts,
  onRefresh,
}) => {
  const isAdmin = user.role === 'ADMIN';
  const [searchQuery, setSearchQuery] = useState('');
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [alertDate, setAlertDate] = useState(new Date().toISOString().slice(0, 10));
  const [priority, setPriority] = useState<AlertPriority>('HIGH');
  const [busy, setBusy] = useState(false);
  const [feedback, setFeedback] = useState<{ type: 'error' | 'success'; text: string } | null>(null);

  const filtered = alerts.filter((a) => {
    const q = searchQuery.trim().toLowerCase();
    if (!q) return true;
    return a.title.toLowerCase().includes(q) || a.description.toLowerCase().includes(q);
  });

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setFeedback(null);
    setBusy(true);
    try {
      await api.createAlert({ title, description, alertDate, priority });
      setTitle('');
      setDescription('');
      setFeedback({ type: 'success', text: 'Emergency alert broadcast to campus.' });
      await onRefresh();
    } catch (err) {
      setFeedback({ type: 'error', text: err instanceof Error ? err.message : 'Failed to publish alert.' });
    } finally {
      setBusy(false);
    }
  };

  const handleDelete = async (alertId: number) => {
    setFeedback(null);
    try {
      await api.deleteAlert(alertId);
      await onRefresh();
    } catch (err) {
      setFeedback({ type: 'error', text: err instanceof Error ? err.message : 'Failed to delete alert.' });
    }
  };

  return (
    <div className="space-y-6">
      <div className="bg-white border border-slate-200 rounded-xl p-4 flex flex-wrap items-center justify-between gap-4">
        <div className="relative flex-1 min-w-[240px] max-w-md">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Filter announcements by title or details..."
            className="w-full h-10 pl-9 pr-3 text-sm border border-slate-200 rounded-lg bg-white text-slate-900 focus:outline-none focus:ring-2 focus:ring-blue-600"
          />
        </div>
        <span className="text-xs text-slate-500 tabular-nums">
          {filtered.length} active notifications
        </span>
      </div>

      {feedback && (
        <div
          role="status"
          className={`p-3 rounded-lg border text-sm ${
            feedback.type === 'error'
              ? 'border-red-200 bg-red-50 text-red-700'
              : 'border-emerald-200 bg-emerald-50 text-emerald-800'
          }`}
        >
          {feedback.text}
        </div>
      )}

      <div className={`grid grid-cols-1 ${isAdmin ? 'xl:grid-cols-3' : ''} gap-6 items-start`}>
        <div className={`${isAdmin ? 'xl:col-span-2' : ''} space-y-3`}>
          {filtered.length === 0 ? (
            <div className="bg-white border border-slate-200 rounded-xl py-12 px-6 text-center text-sm text-slate-500">
              No campus alerts match your filter.
            </div>
          ) : (
            filtered.map((alert) => {
              const isHigh = alert.priority === 'HIGH';
              const isMed = alert.priority === 'MEDIUM';
              return (
                <div
                  key={alert.alertId}
                  className={`rounded-xl p-5 border ${
                    isHigh
                      ? 'border-red-300 bg-red-50/75'
                      : isMed
                      ? 'border-amber-200 bg-amber-50/40'
                      : 'border-slate-200 bg-white'
                  }`}
                >
                  <div className="flex items-start justify-between gap-4">
                    <div className="space-y-1.5">
                      <div className="flex flex-wrap items-center gap-2">
                        {isHigh && <AlertTriangle className="w-4 h-4 text-red-600 shrink-0" />}
                        <h3 className={`text-base font-semibold ${isHigh ? 'text-red-900' : 'text-slate-900'}`}>
                          {alert.title}
                        </h3>
                      </div>
                      <div className="flex items-center gap-2 text-xs">
                        <span
                          className={`font-semibold ${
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
                        <span className="font-mono tabular-nums text-slate-500">{alert.alertDate}</span>
                      </div>
                      <p className="text-sm text-slate-700 leading-relaxed pt-1">{alert.description}</p>
                    </div>

                    {isAdmin && (
                      <button
                        type="button"
                        onClick={() => handleDelete(alert.alertId)}
                        title="Delete alert"
                        className="p-2 text-slate-400 hover:text-red-600 rounded-lg hover:bg-red-100/60 transition-colors cursor-pointer shrink-0"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    )}
                  </div>
                </div>
              );
            })
          )}
        </div>

        {isAdmin && (
          <form onSubmit={handleSubmit} className="bg-white border border-slate-200 rounded-xl p-6 space-y-4">
            <h2 className="text-base font-semibold text-slate-900">Create Emergency Announcement</h2>

            <div className="space-y-1.5">
              <label className="block text-xs font-medium text-slate-600">Alert Title</label>
              <input
                type="text"
                required
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="e.g. Severe Weather Campus Closure"
                className="w-full h-10 px-3 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
              />
            </div>

            <div className="grid grid-cols-2 gap-3">
              <div className="space-y-1.5">
                <label className="block text-xs font-medium text-slate-600">Priority</label>
                <select
                  value={priority}
                  onChange={(e) => setPriority(e.target.value as AlertPriority)}
                  className="w-full h-10 px-2.5 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
                >
                  <option value="HIGH">High Priority</option>
                  <option value="MEDIUM">Medium Priority</option>
                  <option value="LOW">Low Priority</option>
                </select>
              </div>
              <div className="space-y-1.5">
                <label className="block text-xs font-medium text-slate-600">Alert Date</label>
                <input
                  type="date"
                  required
                  value={alertDate}
                  onChange={(e) => setAlertDate(e.target.value)}
                  className="w-full h-10 px-2.5 text-sm font-mono border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
                />
              </div>
            </div>

            <div className="space-y-1.5">
              <label className="block text-xs font-medium text-slate-600">Description</label>
              <textarea
                required
                rows={4}
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="Clear action instructions for students and faculty..."
                className="w-full p-3 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
              />
            </div>

            <button
              type="submit"
              disabled={busy}
              className="w-full h-10 px-4 inline-flex items-center justify-center gap-2 bg-red-600 hover:bg-red-700 disabled:opacity-60 text-white text-sm font-medium rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
            >
              <Bell className="w-4 h-4" />
              Publish Alert
            </button>
          </form>
        )}
      </div>
    </div>
  );
};
