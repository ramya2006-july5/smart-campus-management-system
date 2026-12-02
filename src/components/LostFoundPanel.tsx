import React, { useState } from 'react';
import { CheckCircle2, Clock, Plus, Search, Trash2 } from 'lucide-react';
import { api } from '../api';
import { ItemStatus, LostFoundItem, ReportType, UserSession } from '../types';

interface LostFoundPanelProps {
  user: UserSession;
  items: LostFoundItem[];
  onRefresh: () => Promise<void>;
}

type FilterOption = 'ALL' | 'LOST' | 'FOUND' | 'PENDING' | 'CLAIMED';

export const LostFoundPanel: React.FC<LostFoundPanelProps> = ({ user, items, onRefresh }) => {
  const isAdmin = user.role === 'ADMIN';
  const [searchQuery, setSearchQuery] = useState('');
  const [filter, setFilter] = useState<FilterOption>('ALL');

  const [reportType, setReportType] = useState<ReportType>('LOST');
  const [itemName, setItemName] = useState('');
  const [description, setDescription] = useState('');
  const [location, setLocation] = useState('');
  const [reportedDate, setReportedDate] = useState(new Date().toISOString().slice(0, 10));
  const [contactInfo, setContactInfo] = useState('');
  const [busy, setBusy] = useState(false);
  const [feedback, setFeedback] = useState<{ type: 'error' | 'success'; text: string } | null>(null);

  const filtered = items.filter((item) => {
    if (filter === 'LOST' && item.reportType !== 'LOST') return false;
    if (filter === 'FOUND' && item.reportType !== 'FOUND') return false;
    if (filter === 'PENDING' && item.status !== 'PENDING') return false;
    if (filter === 'CLAIMED' && item.status !== 'CLAIMED') return false;
    const q = searchQuery.trim().toLowerCase();
    if (!q) return true;
    return (
      item.itemName.toLowerCase().includes(q) ||
      item.description.toLowerCase().includes(q) ||
      item.location.toLowerCase().includes(q)
    );
  });

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setFeedback(null);
    setBusy(true);
    try {
      await api.reportLostFound({
        reportType,
        itemName,
        description,
        location,
        reportedDate,
        contactInfo,
      });
      setItemName('');
      setDescription('');
      setLocation('');
      setContactInfo('');
      setFeedback({ type: 'success', text: 'Report submitted successfully.' });
      await onRefresh();
    } catch (err) {
      setFeedback({ type: 'error', text: err instanceof Error ? err.message : 'Failed to submit report.' });
    } finally {
      setBusy(false);
    }
  };

  const handleStatusChange = async (itemId: number, status: ItemStatus) => {
    setFeedback(null);
    try {
      await api.updateLostFoundStatus(itemId, status);
      await onRefresh();
    } catch (err) {
      setFeedback({ type: 'error', text: err instanceof Error ? err.message : 'Failed to update status.' });
    }
  };

  const handleDelete = async (itemId: number) => {
    setFeedback(null);
    try {
      await api.deleteLostFound(itemId);
      await onRefresh();
    } catch (err) {
      setFeedback({ type: 'error', text: err instanceof Error ? err.message : 'Failed to delete item.' });
    }
  };

  const filters: { id: FilterOption; label: string }[] = [
    { id: 'ALL', label: 'All' },
    { id: 'LOST', label: 'Lost' },
    { id: 'FOUND', label: 'Found' },
    { id: 'PENDING', label: 'Pending' },
    { id: 'CLAIMED', label: 'Claimed' },
  ];

  return (
    <div className="space-y-6">
      {/* Search & Filter Toolbar */}
      <div className="bg-white border border-slate-200 rounded-xl p-4 flex flex-wrap items-center justify-between gap-4">
        <div className="relative flex-1 min-w-[240px] max-w-md">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search items by name, description, or location..."
            className="w-full h-10 pl-9 pr-3 text-sm border border-slate-200 rounded-lg bg-white text-slate-900 focus:outline-none focus:ring-2 focus:ring-blue-600"
          />
        </div>

        <div className="flex items-center gap-1 p-1 bg-slate-100 rounded-lg">
          {filters.map((f) => (
            <button
              key={f.id}
              type="button"
              onClick={() => setFilter(f.id)}
              className={`px-3 py-1.5 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
                filter === f.id
                  ? 'bg-white text-slate-900 shadow-sm'
                  : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              {f.label}
            </button>
          ))}
        </div>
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

      <div className="grid grid-cols-1 xl:grid-cols-3 gap-6 items-start">
        {/* Reports List */}
        <div className="xl:col-span-2 bg-white border border-slate-200 rounded-xl divide-y divide-slate-100">
          {filtered.length === 0 ? (
            <div className="py-12 px-6 text-center text-sm text-slate-500">
              No Lost & Found reports match your current filter.
            </div>
          ) : (
            filtered.map((item) => {
              const isClaimed = item.status === 'CLAIMED';
              return (
                <div key={item.itemId} className="p-5 flex flex-col sm:flex-row sm:items-start justify-between gap-4">
                  <div className="space-y-1.5">
                    <h3 className="text-base font-semibold text-slate-900">{item.itemName}</h3>
                    <div className="flex flex-wrap items-center gap-2 text-xs text-slate-500">
                      <span className="font-semibold text-slate-700">
                        {item.reportType === 'LOST' ? 'Lost Item' : 'Found Item'}
                      </span>
                      <span aria-hidden="true">·</span>
                      <span>{item.location}</span>
                      <span aria-hidden="true">·</span>
                      <span className="font-mono tabular-nums">{item.reportedDate}</span>
                      <span aria-hidden="true">·</span>
                      <span className="inline-flex items-center gap-1 font-medium">
                        {isClaimed ? (
                          <>
                            <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600" />
                            <span className="text-emerald-700">Claimed</span>
                          </>
                        ) : (
                          <>
                            <Clock className="w-3.5 h-3.5 text-amber-600" />
                            <span className="text-amber-700">Pending</span>
                          </>
                        )}
                      </span>
                    </div>
                    <p className="text-sm text-slate-600 leading-relaxed">{item.description}</p>
                    <p className="text-xs text-slate-500">
                      Contact: <span className="text-slate-700 font-medium">{item.contactInfo}</span>
                    </p>
                  </div>

                  {isAdmin && (
                    <div className="flex items-center gap-2 shrink-0">
                      {isClaimed ? (
                        <button
                          type="button"
                          onClick={() => handleStatusChange(item.itemId, 'PENDING')}
                          className="h-8 px-3 text-xs font-medium text-slate-700 bg-white hover:bg-slate-50 border border-slate-200 rounded-lg whitespace-nowrap shrink-0 cursor-pointer"
                        >
                          Mark Pending
                        </button>
                      ) : (
                        <button
                          type="button"
                          onClick={() => handleStatusChange(item.itemId, 'CLAIMED')}
                          className="h-8 px-3 text-xs font-medium text-white bg-blue-700 hover:bg-blue-800 rounded-lg whitespace-nowrap shrink-0 cursor-pointer"
                        >
                          Mark Claimed
                        </button>
                      )}
                      <button
                        type="button"
                        onClick={() => handleDelete(item.itemId)}
                        title="Delete report"
                        className="p-2 text-slate-400 hover:text-red-600 rounded-lg hover:bg-red-50 transition-colors cursor-pointer"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  )}
                </div>
              );
            })
          )}
        </div>

        {/* Report Submission Form */}
        <form onSubmit={handleSubmit} className="bg-white border border-slate-200 rounded-xl p-6 space-y-4">
          <h2 className="text-base font-semibold text-slate-900">Report Lost or Found Item</h2>

          <div className="grid grid-cols-2 gap-1 p-1 bg-slate-100 rounded-lg">
            {(['LOST', 'FOUND'] as ReportType[]).map((type) => (
              <button
                key={type}
                type="button"
                onClick={() => setReportType(type)}
                className={`py-2 text-xs font-medium rounded-md transition-colors cursor-pointer ${
                  reportType === type
                    ? 'bg-white text-slate-900 shadow-sm'
                    : 'text-slate-600 hover:text-slate-900'
                }`}
              >
                {type === 'LOST' ? 'Lost Item' : 'Found Item'}
              </button>
            ))}
          </div>

          <div className="space-y-1.5">
            <label className="block text-xs font-medium text-slate-600">Item Name</label>
            <input
              type="text"
              required
              value={itemName}
              onChange={(e) => setItemName(e.target.value)}
              placeholder="e.g. Black Dell Laptop Charger"
              className="w-full h-10 px-3 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
            />
          </div>

          <div className="space-y-1.5">
            <label className="block text-xs font-medium text-slate-600">Description</label>
            <textarea
              required
              rows={3}
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Distinguishing marks, color, brand..."
              className="w-full p-3 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
            />
          </div>

          <div className="space-y-1.5">
            <label className="block text-xs font-medium text-slate-600">Location</label>
            <input
              type="text"
              required
              value={location}
              onChange={(e) => setLocation(e.target.value)}
              placeholder="Library Floor 2, Lab 104..."
              className="w-full h-10 px-3 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
            />
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div className="space-y-1.5">
              <label className="block text-xs font-medium text-slate-600">Date</label>
              <input
                type="date"
                required
                value={reportedDate}
                onChange={(e) => setReportedDate(e.target.value)}
                className="w-full h-10 px-2.5 text-sm font-mono border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
              />
            </div>
            <div className="space-y-1.5">
              <label className="block text-xs font-medium text-slate-600">Contact Info</label>
              <input
                type="text"
                required
                value={contactInfo}
                onChange={(e) => setContactInfo(e.target.value)}
                placeholder="Email or phone"
                className="w-full h-10 px-3 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={busy}
            className="w-full h-10 px-4 inline-flex items-center justify-center gap-2 bg-blue-700 hover:bg-blue-800 disabled:opacity-60 text-white text-sm font-medium rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Plus className="w-4 h-4" />
            Submit Report
          </button>
        </form>
      </div>
    </div>
  );
};
