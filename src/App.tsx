/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { ArrowRight, CheckCircle2, FolderCode, KeyRound, Terminal } from 'lucide-react';

export default function App() {
  return (
    <div className="min-h-screen bg-[#141519] text-white p-6 md:p-12 font-sans">
      <div className="max-w-4xl mx-auto space-y-6">
        <div className="rounded-2xl bg-gradient-to-r from-[#ff5a79] to-[#ff8c5a] p-6 md:p-8 shadow-lg">
          <div className="inline-flex items-center gap-2 rounded-full bg-black/25 px-3 py-1 text-xs font-semibold mb-3">
            <FolderCode className="w-3.5 h-3.5" />
            Java 17 + Spring Boot 3.3.5 + Thymeleaf + H2
          </div>
          <h1 className="text-2xl md:text-3xl font-bold tracking-tight mb-2">
            SkillSwap — Ready to Download &amp; Run Locally
          </h1>
          <p className="text-sm text-white/90 max-w-2xl">
            The complete Spring Boot codebase is saved in the <code className="bg-black/25 px-1.5 py-0.5 rounded">/skillswap</code> folder.
            Because AI Studio runs only Node.js in the cloud preview, <code className="bg-black/25 px-1.5 py-0.5 rounded">http://localhost:8080</code> will
            only open after you download the project and start Spring Boot on your computer.
          </p>
        </div>

        <div className="rounded-2xl bg-[#202127] border border-white/10 p-6 space-y-4">
          <h2 className="text-lg font-semibold flex items-center gap-2">
            <Terminal className="w-5 h-5 text-[#ff5a79]" />
            How to Run SkillSwap on Your PC (Windows / Mac / Linux)
          </h2>
          <ol className="space-y-3 text-sm text-gray-300 list-decimal list-inside">
            <li>Download / export this project from Google AI Studio and extract the ZIP file.</li>
            <li>Open the <code className="text-white bg-white/10 px-1.5 py-0.5 rounded">skillswap</code> subfolder in <strong>IntelliJ IDEA</strong>, <strong>VS Code</strong>, or PowerShell/Terminal (requires <strong>JDK 17 or 21</strong> and <strong>Maven</strong>).</li>
            <li>
              Run the application:
              <pre className="mt-2 rounded-xl bg-[#141519] border border-white/10 p-3 text-xs text-emerald-400 overflow-x-auto">
                cd skillswap{'\n'}mvn spring-boot:run
              </pre>
            </li>
            <li>Once Tomcat starts on port 8080, open <code className="text-white bg-white/10 px-1.5 py-0.5 rounded">http://localhost:8080</code> in your browser.</li>
          </ol>
        </div>

        <div className="grid md:grid-cols-2 gap-4">
          <div className="rounded-2xl bg-[#202127] border border-white/10 p-6 space-y-3">
            <h3 className="text-base font-semibold flex items-center gap-2">
              <KeyRound className="w-4 h-4 text-[#2dd4bf]" />
              Demo Login Credentials
            </h3>
            <div className="space-y-2 text-xs text-gray-300">
              <div className="p-2.5 rounded-xl bg-[#141519] border border-white/5">
                <span className="text-gray-400">Student 1:</span>{' '}
                <code className="text-white">navadeep@skillswap.com</code> / <code className="text-white">Student@123</code>
              </div>
              <div className="p-2.5 rounded-xl bg-[#141519] border border-white/5">
                <span className="text-gray-400">Student 2:</span>{' '}
                <code className="text-white">student2@skillswap.com</code> / <code className="text-white">Student@123</code>
              </div>
              <div className="p-2.5 rounded-xl bg-[#141519] border border-white/5">
                <span className="text-gray-400">Admin:</span>{' '}
                <code className="text-white">admin@skillswap.com</code> / <code className="text-white">Admin@123</code>
              </div>
            </div>
          </div>

          <div className="rounded-2xl bg-[#202127] border border-white/10 p-6 space-y-3">
            <h3 className="text-base font-semibold flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-[#4c8dff]" />
              Included Spring Boot Modules
            </h3>
            <ul className="space-y-1.5 text-xs text-gray-300">
              <li className="flex items-center gap-2"><ArrowRight className="w-3.5 h-3.5 text-[#ff5a79]" /> Spring Security 6 + BCrypt Auth &amp; Role Protection</li>
              <li className="flex items-center gap-2"><ArrowRight className="w-3.5 h-3.5 text-[#ff5a79]" /> Explainable Java Mutual &amp; One-Way Skill Matching</li>
              <li className="flex items-center gap-2"><ArrowRight className="w-3.5 h-3.5 text-[#ff5a79]" /> Exchange Requests &amp; Dual-Confirmation Workflow</li>
              <li className="flex items-center gap-2"><ArrowRight className="w-3.5 h-3.5 text-[#ff5a79]" /> DB Messaging, Notifications, Reviews &amp; Admin Reports</li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  );
}
