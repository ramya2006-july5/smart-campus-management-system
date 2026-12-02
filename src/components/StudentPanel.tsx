import React, { useState } from 'react';
import { Download, Plus, Search, Trash2, Pencil } from 'lucide-react';
import { api } from '../api';
import { Student, UserSession } from '../types';

interface StudentPanelProps {
  user: UserSession;
  students: Student[];
  onRefresh: () => Promise<void>;
}

const emptyForm: Student = {
  studentId: '',
  name: '',
  department: '',
  year: 1,
  email: '',
  phoneNumber: '',
};

export const StudentPanel: React.FC<StudentPanelProps> = ({ user, students, onRefresh }) => {
  const isAdmin = user.role === 'ADMIN';
  const [searchQuery, setSearchQuery] = useState('');
  const [form, setForm] = useState<Student>(emptyForm);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [confirmDeleteId, setConfirmDeleteId] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [feedback, setFeedback] = useState<{ type: 'error' | 'success'; text: string } | null>(null);

  const filtered = students.filter((s) => {
    const q = searchQuery.trim().toLowerCase();
    if (!q) return true;
    return (
      s.studentId.toLowerCase().includes(q) ||
      s.name.toLowerCase().includes(q) ||
      s.department.toLowerCase().includes(q)
    );
  });

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setFeedback(null);
    setBusy(true);
    try {
      if (editingId) {
        await api.updateStudent(editingId, {
          name: form.name,
          department: form.department,
          year: Number(form.year),
          email: form.email,
          phoneNumber: form.phoneNumber,
        });
        setFeedback({ type: 'success', text: `Updated student ${editingId}.` });
      } else {
        await api.addStudent({ ...form, year: Number(form.year) });
        setFeedback({ type: 'success', text: `Registered student ${form.studentId}.` });
      }
      setForm(emptyForm);
      setEditingId(null);
      await onRefresh();
    } catch (err) {
      setFeedback({ type: 'error', text: err instanceof Error ? err.message : 'Operation failed.' });
    } finally {
      setBusy(false);
    }
  };

  const handleEdit = (student: Student) => {
    setForm(student);
    setEditingId(student.studentId);
    setFeedback(null);
    setConfirmDeleteId(null);
  };

  const handleDelete = async (studentId: string) => {
    setFeedback(null);
    setBusy(true);
    try {
      await api.deleteStudent(studentId);
      if (editingId === studentId) {
        setEditingId(null);
        setForm(emptyForm);
      }
      setConfirmDeleteId(null);
      setFeedback({ type: 'success', text: `Deleted student ${studentId}.` });
      await onRefresh();
    } catch (err) {
      setFeedback({ type: 'error', text: err instanceof Error ? err.message : 'Delete failed.' });
    } finally {
      setBusy(false);
    }
  };

  const handleExportCsv = () => {
    const header = 'Student ID,Name,Department,Year,Email,Phone Number';
    const escape = (val: string | number) => {
      const s = String(val ?? '').replace(/"/g, '""');
      return s.includes(',') || s.includes('"') ? `"${s}"` : s;
    };
    const rows = filtered.map((s) =>
      [s.studentId, s.name, s.department, s.year, s.email, s.phoneNumber].map(escape).join(',')
    );
    const blob = new Blob([[header, ...rows].join('\n')], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'students_export.csv';
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="space-y-6">
      {/* Search & Export Toolbar */}
      <div className="bg-white border border-slate-200 rounded-xl p-4 flex flex-wrap items-center justify-between gap-4">
        <div className="relative flex-1 min-w-[240px] max-w-md">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search by Student ID, name, or department..."
            className="w-full h-10 pl-9 pr-3 text-sm border border-slate-200 rounded-lg bg-white text-slate-900 focus:outline-none focus:ring-2 focus:ring-blue-600"
          />
        </div>
        <div className="flex items-center gap-3">
          <span className="text-xs text-slate-500 tabular-nums whitespace-nowrap">
            {filtered.length} of {students.length} records
          </span>
          <button
            type="button"
            onClick={handleExportCsv}
            className="inline-flex items-center gap-2 h-10 px-4 text-xs font-medium text-slate-700 bg-white hover:bg-slate-50 border border-slate-200 rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
          >
            <Download className="w-3.5 h-3.5" />
            Export CSV
          </button>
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

      <div className={`grid grid-cols-1 ${isAdmin ? 'xl:grid-cols-3' : ''} gap-6 items-start`}>
        {/* Data Table */}
        <div className={`${isAdmin ? 'xl:col-span-2' : ''} bg-white border border-slate-200 rounded-xl overflow-hidden`}>
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="border-b border-slate-200 bg-slate-50/80 text-xs font-medium text-slate-600">
                  <th className="py-3 px-4 whitespace-nowrap">Student ID</th>
                  <th className="py-3 px-4 whitespace-nowrap">Name</th>
                  <th className="py-3 px-4 whitespace-nowrap">Department</th>
                  <th className="py-3 px-4 whitespace-nowrap text-right">Year</th>
                  <th className="py-3 px-4 whitespace-nowrap">Contact</th>
                  {isAdmin && <th className="py-3 px-4 whitespace-nowrap text-right">Actions</th>}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 text-sm">
                {filtered.length === 0 ? (
                  <tr>
                    <td colSpan={isAdmin ? 6 : 5} className="py-10 px-4 text-center text-slate-500">
                      No matching student records found.
                    </td>
                  </tr>
                ) : (
                  filtered.map((student) => (
                    <tr key={student.studentId} className="hover:bg-slate-50/80 transition-colors">
                      <td className="py-3 px-4 font-mono text-xs font-medium text-slate-900 tabular-nums whitespace-nowrap">
                        {student.studentId}
                      </td>
                      <td className="py-3 px-4 font-medium text-slate-900 whitespace-nowrap">
                        {student.name}
                      </td>
                      <td className="py-3 px-4 text-slate-600">{student.department}</td>
                      <td className="py-3 px-4 text-right font-mono tabular-nums text-slate-700">
                        {student.year}
                      </td>
                      <td className="py-3 px-4 text-xs text-slate-600">
                        <div>{student.email}</div>
                        <div className="font-mono text-slate-500 tabular-nums">{student.phoneNumber}</div>
                      </td>
                      {isAdmin && (
                        <td className="py-3 px-4 text-right whitespace-nowrap">
                          {confirmDeleteId === student.studentId ? (
                            <div className="inline-flex items-center gap-2">
                              <button
                                type="button"
                                disabled={busy}
                                onClick={() => handleDelete(student.studentId)}
                                className="px-2.5 py-1 text-xs font-medium text-white bg-red-600 hover:bg-red-700 rounded cursor-pointer"
                              >
                                Confirm
                              </button>
                              <button
                                type="button"
                                onClick={() => setConfirmDeleteId(null)}
                                className="px-2.5 py-1 text-xs font-medium text-slate-600 hover:text-slate-900 cursor-pointer"
                              >
                                Cancel
                              </button>
                            </div>
                          ) : (
                            <div className="inline-flex items-center gap-2">
                              <button
                                type="button"
                                onClick={() => handleEdit(student)}
                                title="Edit student"
                                className="p-1.5 text-slate-500 hover:text-blue-700 rounded hover:bg-blue-50 transition-colors cursor-pointer"
                              >
                                <Pencil className="w-3.5 h-3.5" />
                              </button>
                              <button
                                type="button"
                                onClick={() => setConfirmDeleteId(student.studentId)}
                                title="Delete student"
                                className="p-1.5 text-slate-500 hover:text-red-600 rounded hover:bg-red-50 transition-colors cursor-pointer"
                              >
                                <Trash2 className="w-3.5 h-3.5" />
                              </button>
                            </div>
                          )}
                        </td>
                      )}
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>

        {/* Admin Form */}
        {isAdmin && (
          <form
            onSubmit={handleSubmit}
            className="bg-white border border-slate-200 rounded-xl p-6 space-y-4"
          >
            <div className="flex items-center justify-between">
              <h2 className="text-base font-semibold text-slate-900">
                {editingId ? `Update ${editingId}` : 'Register New Student'}
              </h2>
              {editingId && (
                <button
                  type="button"
                  onClick={() => {
                    setEditingId(null);
                    setForm(emptyForm);
                  }}
                  className="text-xs font-medium text-slate-500 hover:text-slate-900 cursor-pointer"
                >
                  Cancel edit
                </button>
              )}
            </div>

            <div className="space-y-1.5">
              <label className="block text-xs font-medium text-slate-600">Student ID</label>
              <input
                type="text"
                required
                disabled={Boolean(editingId)}
                value={form.studentId}
                onChange={(e) => setForm({ ...form, studentId: e.target.value })}
                placeholder="e.g. CS2026042"
                className="w-full h-10 px-3 text-sm font-mono border border-slate-200 rounded-lg bg-white disabled:bg-slate-50 disabled:text-slate-500 focus:outline-none focus:ring-2 focus:ring-blue-600"
              />
            </div>

            <div className="space-y-1.5">
              <label className="block text-xs font-medium text-slate-600">Full Name</label>
              <input
                type="text"
                required
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                placeholder="Full student name"
                className="w-full h-10 px-3 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
              />
            </div>

            <div className="grid grid-cols-3 gap-3">
              <div className="col-span-2 space-y-1.5">
                <label className="block text-xs font-medium text-slate-600">Department</label>
                <input
                  type="text"
                  required
                  value={form.department}
                  onChange={(e) => setForm({ ...form, department: e.target.value })}
                  placeholder="Computer Science"
                  className="w-full h-10 px-3 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
                />
              </div>
              <div className="space-y-1.5">
                <label className="block text-xs font-medium text-slate-600">Year</label>
                <select
                  value={form.year}
                  onChange={(e) => setForm({ ...form, year: Number(e.target.value) })}
                  className="w-full h-10 px-2.5 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
                >
                  {[1, 2, 3, 4, 5, 6].map((yr) => (
                    <option key={yr} value={yr}>
                      Year {yr}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            <div className="space-y-1.5">
              <label className="block text-xs font-medium text-slate-600">Email</label>
              <input
                type="email"
                required
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                placeholder="student@campus.edu"
                className="w-full h-10 px-3 text-sm border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
              />
            </div>

            <div className="space-y-1.5">
              <label className="block text-xs font-medium text-slate-600">Phone Number</label>
              <input
                type="text"
                required
                value={form.phoneNumber}
                onChange={(e) => setForm({ ...form, phoneNumber: e.target.value })}
                placeholder="+1-555-0199"
                className="w-full h-10 px-3 text-sm font-mono border border-slate-200 rounded-lg bg-white focus:outline-none focus:ring-2 focus:ring-blue-600"
              />
            </div>

            <button
              type="submit"
              disabled={busy}
              className="w-full h-10 px-4 inline-flex items-center justify-center gap-2 bg-blue-700 hover:bg-blue-800 disabled:opacity-60 text-white text-sm font-medium rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
            >
              <Plus className="w-4 h-4" />
              {editingId ? 'Save Changes' : 'Add Student'}
            </button>
          </form>
        )}
      </div>
    </div>
  );
};
