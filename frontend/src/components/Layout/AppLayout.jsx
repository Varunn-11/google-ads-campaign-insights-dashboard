import React, { useState } from 'react';
import Sidebar from '../Sidebar/Sidebar';
import Navbar from '../Navbar/Navbar';

export default function AppLayout({ title, action, children }) {
  const [sidebarOpen, setSidebarOpen] = useState(false);

  return (
    <div className="app-shell">
      <Sidebar isOpen={sidebarOpen} onClose={() => setSidebarOpen(false)} />
      <div className="app-main">
        <Navbar
          title={title}
          action={action}
          onToggleSidebar={() => setSidebarOpen((prev) => !prev)}
        />
        <main className="app-content">{children}</main>
      </div>
    </div>
  );
}
