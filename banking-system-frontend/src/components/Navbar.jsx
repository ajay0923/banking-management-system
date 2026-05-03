import { Bell, Building2, LogOut, Menu, Moon, Sun, UserCircle } from 'lucide-react';
import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { publicApi } from '../api/publicApi.js';
import { useAuth } from '../context/AuthContext.jsx';

function noticesForRole(role) {
  if (role === 'ADMIN') {
    return [
      'Branch compliance logs are ready for review.',
      'New manager onboarding requests need approval.',
      'Audit dashboard synced successfully.',
    ];
  }
  if (role === 'MANAGER') {
    return [
      'Branch staffing report has been refreshed.',
      'Two tickets remain open in your branch.',
      'Transaction review queue updated.',
    ];
  }
  if (role === 'STAFF') {
    return [
      'Assigned tickets are waiting for action.',
      'Today\'s deposits have been reconciled.',
      'Search and servicing tools are live.',
    ];
  }
  return [
    'Your latest statement is ready to download.',
    'Transfer PIN can be generated from My Account.',
    'Card request updates appear here.',
  ];
}

export default function Navbar({ onMenuClick }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [bank, setBank] = useState({ name: 'INTERNAL TRUST BANK' });
  const [profileOpen, setProfileOpen] = useState(false);
  const [notificationsOpen, setNotificationsOpen] = useState(false);
  const [dark, setDark] = useState(() => localStorage.getItem('bank_theme') === 'dark');
  const notices = noticesForRole(user?.role);

  useEffect(() => {
    publicApi.bankInfo().then(setBank).catch(() => {});
  }, []);

  useEffect(() => {
    document.documentElement.dataset.theme = dark ? 'dark' : 'light';
    localStorage.setItem('bank_theme', dark ? 'dark' : 'light');
  }, [dark]);

  const handleLogout = () => {
    logout();
    navigate('/login', { replace: true });
  };

  return (
    <header className="topbar">
      <div className="brandCluster">
        <button className="iconButton mobileOnly" type="button" onClick={onMenuClick} title="Menu">
          <Menu size={18} />
        </button>
        <button className="brandButton" type="button" onClick={() => navigate('/')}>
          <Building2 size={22} />
          <span>{bank.name}</span>
        </button>
      </div>
      {user && (
        <div className="topbarRight">
          <button
            className="iconButton notifyButton"
            type="button"
            title="Notifications"
            onClick={() => {
              setNotificationsOpen((value) => !value);
              setProfileOpen(false);
            }}
          >
            <Bell size={18} />
            <span className="notificationBadge">{notices.length}</span>
          </button>
          {notificationsOpen && (
            <div className="notificationPanel">
              <div className="notificationHeader">
                <strong>Notifications</strong>
                <button className="ghostButton compactButton" type="button" onClick={() => setNotificationsOpen(false)}>
                  Close
                </button>
              </div>
              <div className="notificationList">
                {notices.map((notice) => (
                  <div className="notificationItem" key={notice}>
                    <span className="notificationDot" />
                    <p>{notice}</p>
                  </div>
                ))}
              </div>
            </div>
          )}
          <button className="iconButton" type="button" onClick={() => setDark((value) => !value)} title="Toggle dark mode">
            {dark ? <Sun size={18} /> : <Moon size={18} />}
          </button>
          <button
            className="profileButton"
            type="button"
            onClick={() => {
              setProfileOpen((value) => !value);
              setNotificationsOpen(false);
            }}
          >
            <UserCircle size={22} />
            <span>
              <strong>{user.name || user.username}</strong>
              <small>{user.role}</small>
            </span>
          </button>
          {profileOpen && (
            <div className="profileMenu">
              <button type="button" onClick={() => navigate('/profile')}>
                View Profile
              </button>
              <button type="button" onClick={() => navigate('/about')}>
                About Bank
              </button>
              <button type="button" onClick={handleLogout}>
                <LogOut size={16} />
                Logout
              </button>
            </div>
          )}
        </div>
      )}
    </header>
  );
}
