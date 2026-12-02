import React, { useState } from 'react';
import { Plus, Search, Trash2 } from 'lucide-react';
import { api } from '../api';
import { Skill, SkillCategory, UserSession } from '../types';

interface SkillSharingPanelProps {
  user: UserSession;
  skills: Skill[];
  onRefresh: () => Promise<void>;
}

type CategoryFilter = 'ALL' | SkillCategory;

export const SkillSharingPanel: React.FC<SkillSharingPanelProps> = ({ user, skills, onRefresh }) => {
  const [searchQuery, setSearchQuery] = useState('');
  const [categoryFilter, setCategoryFilter] = useState<CategoryFilter>('ALL');

  const [skillName, setSkillName] = useState('');
  const [category, setCategory] = useState<SkillCategory>('TECHNICAL');
  const [description, setDescription] = useState('');
  const [studentName, setStudentName] = useState(user.fullName);
  const [contactDetails, setContactDetails] = useState('');
  const [busy, setBusy] = useState(false);
  const [feedback, setFeedback] = useState<{ type: 'error' | 'success'; text: string } | null>(null);

  const filtered = skills.filter((s) => {
    if (categoryFilter !== 'ALL' && s.category !== categoryFilter) return false;
    const q = searchQuery.trim().toLowerCase();
    if (!q) return true;
    return (
      s.skillName.toLowerCase().includes(q) ||
      s.description.toLowerCase().includes(q) ||
      s.studentName.toLowerCase().includes(q)
    );
  });

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setFeedback(null);
    setBusy(true);
    try {
      await api.postSkill({
        skillName,
        category,
        description,
        studentName,
        contactDetails,
      });
      setSkillName('');
      setDescription('');
      setContactDetails('');
      setFeedback({ type: 'success', text: 'Skill posted to campus exchange.' });
      await onRefresh();
    } catch (err) {
      setFeedback({ type: 'error', text: err instanceof Error ? err.message : 'Failed to post skill.' });
    } finally {
      setBusy(false);
    }
  };

  const handleDelete = async (skillId: number) => {
    setFeedback(null);
    try {
      await api.deleteSkill(skillId);
      await onRefresh();
    } catch (err) {
      setFeedback({ type: 'error', text: err instanceof Error ? err.message : 'Failed to remove skill.' });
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
            placeholder="Search skills, topics, or student mentors..."
            className="w-full h-10 pl-9 pr-3 text-sm border border-slate-200 rounded-lg bg-white text-slate-900 focus:outline-none focus:ring-2 focus:ring-blue-600"
          />
        </div>

        <div className="flex items-center gap-1 p-1 bg-slate-100 rounded-lg">
          {[
            { id: 'ALL' as CategoryFilter, label: 'All Skills' },
            { id: 'TECHNICAL' as CategoryFilter, label: 'Technical' },
            { id: 'NON_TECHNICAL' as CategoryFilter, label: 'Non-Technical' },
          ].map((tab) => (
            <button
              key={tab.id}
              type="button"
              onClick={() => setCategoryFilter(tab.id)}
              className={`px-3 py-1.5 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
                categoryFilter === tab.id
                  ? 'bg-white text-slate-900 shadow-sm'
                  : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              {tab.label}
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
        <div className="xl:col-span-2 grid grid-cols-1 md:grid-cols-2 gap-4">
          {filtered.length === 0 ? (
            <div className="md:col-span-2 bg-white border border-slate-200 rounded-xl py-12 px-6 text-center text-sm text-slate-500">
              No skills match your search criteria.
            </div>
          ) : (
            filtered.map((skill) => {
              const canDelete = user.role === 'ADMIN' || skill.postedByUserId === user.userId;
              return (
                <div
                  key={skill.skillId}
                  className="bg-white border border-slate-200 rounded-xl p-5 flex flex-col justify-between gap-4"
                >
                  <div className="space-y-2">
                    <div className="flex items-start justify-between gap-2">
                      <h3 className="text-base font-semibold text-slate-900">{skill.skillName}</h3>
                      {canDelete && (
                        <button
                          type="button"
                          onClick={() => handleDelete(skill.skillId)}
                          title="Remove skill"
                          className="p-1 text-slate-400 hover:text-red-600 rounded hover:bg-red-50 transition-colors cursor-pointer shrink-0"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      )}
                    </div>
                    <div className="flex items-center gap-2 text-xs text-slate-500">
                      <span>{skill.category === 'TECHNICAL' ? 'Technical' : 'Non-Technical'}</span>
                      <span aria-hidden="true">·</span>
                      <span>Mentor: {skill.studentName}</span>
                    </div>
                    <p className="text-sm text-slate-600 leading-relaxed">{skill.description}</p>
                  </div>
                  <div className="pt-3 border-t border-slate-100 text-xs text-slate-500">
                    Contact: <span className="text-slate-800 font-medium">{skill.contactDetails}</span>
                  </div>
                </div>
              );
            })
          )}
        </div>

        <form onSubmit={handleSubmit} className="bg-white border border-slate-200 rounded-xl p-6 space-y-4">
          <h2 className="text-base font-semibold text-slate-900">Share a Skill You Can Teach</h2>

          <div className="space-y-1.5">
            <label className="block text-xs font-medium text-slate-600">Skill Name</label>
            <input
              type="text"
              required
              value={skillName}
              onChange={(e) => setSkillName(e.target.value)}
              placeholder="e.g. Python Data Analysis"
              className="w-full h-10 px-3 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
            />
          </div>

          <div className="space-y-1.5">
            <label className="block text-xs font-medium text-slate-600">Category</label>
            <select
              value={category}
              onChange={(e) => setCategory(e.target.value as SkillCategory)}
              className="w-full h-10 px-3 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
            >
              <option value="TECHNICAL">Technical</option>
              <option value="NON_TECHNICAL">Non-Technical</option>
            </select>
          </div>

          <div className="space-y-1.5">
            <label className="block text-xs font-medium text-slate-600">Description</label>
            <textarea
              required
              rows={3}
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Topics covered, skill level, and availability..."
              className="w-full p-3 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
            />
          </div>

          <div className="space-y-1.5">
            <label className="block text-xs font-medium text-slate-600">Student Name</label>
            <input
              type="text"
              required
              value={studentName}
              onChange={(e) => setStudentName(e.target.value)}
              className="w-full h-10 px-3 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
            />
          </div>

          <div className="space-y-1.5">
            <label className="block text-xs font-medium text-slate-600">Contact Details</label>
            <input
              type="text"
              required
              value={contactDetails}
              onChange={(e) => setContactDetails(e.target.value)}
              placeholder="Email, Discord, or room number"
              className="w-full h-10 px-3 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
            />
          </div>

          <button
            type="submit"
            disabled={busy}
            className="w-full h-10 px-4 inline-flex items-center justify-center gap-2 bg-blue-700 hover:bg-blue-800 disabled:opacity-60 text-white text-sm font-medium rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Plus className="w-4 h-4" />
            Post Skill
          </button>
        </form>
      </div>
    </div>
  );
};
