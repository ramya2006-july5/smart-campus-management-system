import React, { useEffect, useState } from 'react';
import { Check, Copy, Download, FileCode2, FolderOpen } from 'lucide-react';
import { api } from '../api';
import { JavaProjectFile } from '../types';

export const JavaProjectPanel: React.FC = () => {
  const [files, setFiles] = useState<JavaProjectFile[]>([]);
  const [selectedPath, setSelectedPath] = useState<string>('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [copied, setCopied] = useState(false);

  useEffect(() => {
    let active = true;
    api
      .getJavaProjectFiles()
      .then((list) => {
        if (!active) return;
        setFiles(list);
        const preferred =
          list.find((f) => f.path.endsWith('database/smart_campus.sql')) ||
          list.find((f) => f.path.endsWith('Main.java')) ||
          list[0];
        if (preferred) setSelectedPath(preferred.path);
      })
      .catch((err) => {
        if (active) setError(err instanceof Error ? err.message : 'Unable to load Java files.');
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const selectedFile = files.find((f) => f.path === selectedPath);

  const handleCopy = async () => {
    if (!selectedFile) return;
    await navigator.clipboard.writeText(selectedFile.content);
    setCopied(true);
    setTimeout(() => setCopied(false), 1800);
  };

  const handleDownloadZip = () => {
    const a = document.createElement('a');
    a.href = '/api/java-project/download';
    a.download = 'smart-campus-java.zip';
    a.click();
  };

  if (loading) {
    return (
      <div className="bg-white border border-slate-200 rounded-xl p-8 text-sm text-slate-500">
        Loading Java Swing + MySQL JDBC project source files...
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-red-50 border border-red-200 rounded-xl p-6 text-sm text-red-700">
        {error}
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Top Action Header */}
      <div className="bg-white border border-slate-200 rounded-xl p-5 flex flex-wrap items-center justify-between gap-4">
        <div className="space-y-1">
          <h2 className="text-base font-semibold text-slate-900">
            Java Swing & MySQL JDBC Desktop Project
          </h2>
          <p className="text-xs text-slate-500">
            {files.length} source, SQL, and Maven files organized in smartcampus/ packages · Ready for IntelliJ IDEA, VS Code, or Eclipse
          </p>
        </div>

        <button
          type="button"
          onClick={handleDownloadZip}
          className="h-10 px-4 inline-flex items-center gap-2 bg-blue-700 hover:bg-blue-800 text-white text-xs font-medium rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
        >
          <Download className="w-4 h-4" />
          Download Complete Project (.zip)
        </button>
      </div>

      {/* File Tree + Code Viewer */}
      <div className="grid grid-cols-1 lg:grid-cols-4 gap-6 items-start">
        <div className="bg-white border border-slate-200 rounded-xl p-3 max-h-[640px] overflow-y-auto space-y-1">
          <div className="px-2 py-1.5 text-xs font-semibold text-slate-500 flex items-center gap-1.5">
            <FolderOpen className="w-3.5 h-3.5" />
            smart-campus-java/
          </div>
          {files.map((file) => {
            const isSelected = file.path === selectedPath;
            const shortName = file.path.replace('src/main/java/smartcampus/', 'smartcampus/');
            return (
              <button
                key={file.path}
                type="button"
                onClick={() => setSelectedPath(file.path)}
                title={file.path}
                className={`w-full text-left px-2.5 py-2 rounded-lg text-xs font-mono flex items-center gap-2 transition-colors cursor-pointer ${
                  isSelected
                    ? 'bg-blue-50 text-blue-800 font-medium'
                    : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900'
                }`}
              >
                <FileCode2 className="w-3.5 h-3.5 shrink-0" />
                <span className="truncate">{shortName}</span>
              </button>
            );
          })}
        </div>

        <div className="lg:col-span-3 bg-slate-950 border border-slate-800 rounded-xl overflow-hidden">
          <div className="px-4 py-3 border-b border-slate-800 flex items-center justify-between gap-4 bg-slate-900">
            <span className="text-xs font-mono text-slate-200 truncate">
              {selectedFile?.path}
            </span>
            <button
              type="button"
              onClick={handleCopy}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium text-slate-200 bg-slate-800 hover:bg-slate-700 rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer"
            >
              {copied ? <Check className="w-3.5 h-3.5 text-emerald-400" /> : <Copy className="w-3.5 h-3.5" />}
              {copied ? 'Copied' : 'Copy Code'}
            </button>
          </div>
          <pre className="p-4 text-xs font-mono text-slate-100 overflow-auto max-h-[590px] leading-relaxed">
            <code>{selectedFile?.content}</code>
          </pre>
        </div>
      </div>
    </div>
  );
};
