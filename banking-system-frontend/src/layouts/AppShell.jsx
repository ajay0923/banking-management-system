import { useState } from 'react';
import { Outlet } from 'react-router-dom';
import Navbar from '../components/Navbar.jsx';
import Sidebar from '../components/Sidebar.jsx';

export default function AppShell() {
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [collapsed, setCollapsed] = useState(false);

  return (
    <>
      <Navbar onMenuClick={() => setSidebarOpen((value) => !value)} />
      <main className={`shell ${collapsed ? 'sidebarCollapsed' : ''}`}>
        <Sidebar collapsed={collapsed} open={sidebarOpen} onNavigate={() => setSidebarOpen(false)} />
        <section className="content">
          <button className="collapseButton" type="button" onClick={() => setCollapsed((value) => !value)}>
            {collapsed ? 'Expand Menu' : 'Collapse Menu'}
          </button>
          <Outlet />
        </section>
      </main>
    </>
  );
}
