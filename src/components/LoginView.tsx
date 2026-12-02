import React, { useState } from 'react';
import { Building2, Lock, User as UserIcon } from 'lucide-react';
import { api } from '../api';
import { UserSession } from '../types';

interface LoginViewProps {
  onLoginSuccess: (token: string, user: UserSession) => void;
}

export const LoginView: React.FC<LoginViewProps> = ({ onLoginSuccess }) => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [imgFailed, setImgFailed] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      const res = await api.login(username, password);
      onLoginSuccess(res.token, res.user);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Sign in failed.');
    } finally {
      setSubmitting(false);
    }
  };

  const fillCredentials = (u: string, p: string) => {
    setUsername(u);
    setPassword(p);
    setError(null);
  };

  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-4 md:p-8">
      <div className="w-full max-w-5xl bg-white border border-slate-200 rounded-xl overflow-hidden grid grid-cols-1 lg:grid-cols-2 items-stretch shadow-sm">
        {/* Left Campus Architectural Visual */}
        <div className="relative min-h-[260px] lg:min-h-[580px] bg-slate-900 flex flex-col justify-between overflow-hidden">
          {!imgFailed ? (
            <img
              src="/src/assets/images/campus_login_arch_1796218318226.jpg"
              alt="University academic building courtyard"
              referrerPolicy="no-referrer"
              onError={() => setImgFailed(true)}
              className="absolute inset-0 w-full h-full object-cover"
            />
          ) : (
            <div className="absolute inset-0 bg-gradient-to-br from-slate-900 via-slate-800 to-blue-950 flex items-center justify-center">
              <Building2 className="w-20 h-20 text-slate-600" />
            </div>
          )}
          <div className="absolute inset-0 bg-gradient-to-t from-slate-950/90 via-slate-900/50 to-slate-900/30" />

          <div className="relative z-10 p-8">
            <span className="text-xl font-bold tracking-tight text-white">SmartCampus</span>
          </div>

          <div className="relative z-10 p-8 space-y-3">
            <h1 className="text-2xl md:text-3xl font-semibold text-white tracking-tight leading-snug text-balance">
              Unified campus records, safety alerts, and peer exchange.
            </h1>
            <p className="text-sm text-slate-200 leading-relaxed max-w-md">
              Includes the live role-based workspace and the complete downloadable Java Swing + MySQL JDBC desktop source code.
            </p>
          </div>
        </div>

        {/* Right Sign-In Form */}
        <div className="p-8 md:p-12 flex flex-col justify-center bg-white">
          <div className="max-w-sm w-full mx-auto space-y-6">
            <div className="space-y-1.5">
              <h2 className="text-2xl font-semibold text-slate-900 tracking-tight">
                Sign in to portal
              </h2>
              <p className="text-sm text-slate-500">
                Access Admin or Student modules using your campus account.
              </p>
            </div>

            {error && (
              <div
                role="alert"
                className="p-3 rounded-lg border border-red-200 bg-red-50 text-sm text-red-700"
              >
                {error}
              </div>
            )}

            <form onSubmit={handleSubmit} className="space-y-4">
              <div className="space-y-1.5">
                <label htmlFor="username" className="block text-sm font-medium text-slate-700">
                  Username
                </label>
                <div className="relative">
                  <UserIcon className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none" />
                  <input
                    id="username"
                    type="text"
                    required
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                    placeholder="admin or student1"
                    className="w-full h-10 pl-9 pr-3 text-sm border border-slate-200 rounded-lg bg-white text-slate-900 focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-blue-600"
                  />
                </div>
              </div>

              <div className="space-y-1.5">
                <label htmlFor="password" className="block text-sm font-medium text-slate-700">
                  Password
                </label>
                <div className="relative">
                  <Lock className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none" />
                  <input
                    id="password"
                    type="password"
                    required
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder="Enter password"
                    className="w-full h-10 pl-9 pr-3 text-sm border border-slate-200 rounded-lg bg-white text-slate-900 focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-blue-600"
                  />
                </div>
              </div>

              <button
                type="submit"
                disabled={submitting}
                className="w-full h-10 px-4 bg-blue-700 hover:bg-blue-800 disabled:opacity-60 text-white text-sm font-medium rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
              >
                {submitting ? 'Signing in...' : 'Sign In'}
              </button>
            </form>

            <div className="pt-4 border-t border-slate-200 space-y-2.5">
              <p className="text-xs font-medium text-slate-500">
                Sample test accounts (also seeded in smart_campus.sql)
              </p>
              <div className="grid grid-cols-2 gap-2">
                <button
                  type="button"
                  onClick={() => fillCredentials('admin', 'admin123')}
                  className="px-3 py-2 text-xs font-medium text-slate-700 bg-slate-50 hover:bg-slate-100 border border-slate-200 rounded-lg text-left transition-colors cursor-pointer"
                >
                  <span className="block font-semibold text-slate-900">Admin Demo</span>
                  <span className="font-mono text-slate-500">admin / admin123</span>
                </button>
                <button
                  type="button"
                  onClick={() => fillCredentials('student1', 'student123')}
                  className="px-3 py-2 text-xs font-medium text-slate-700 bg-slate-50 hover:bg-slate-100 border border-slate-200 rounded-lg text-left transition-colors cursor-pointer"
                >
                  <span className="block font-semibold text-slate-900">Student Demo</span>
                  <span className="font-mono text-slate-500">student1 / student123</span>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
