import {
  Banknote,
  Building2,
  ClipboardList,
  CreditCard,
  Gauge,
  Landmark,
  LayoutDashboard,
  MapPin,
  MessageSquare,
  PhoneCall,
  Search,
  Send,
  ShieldCheck,
  UserCog,
  UserPlus,
  Users,
} from 'lucide-react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

const linksByRole = {
  USER: [
    { to: '/user', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/user/account', label: 'My Account', icon: Landmark },
    { to: '/user/transactions', label: 'Transactions', icon: ClipboardList },
    { to: '/user/transfer', label: 'Transfer Money', icon: Send },
    { to: '/user/cards', label: 'Cards', icon: CreditCard },
    { to: '/user/enquiries', label: 'Complaints / Enquiries', icon: MessageSquare },
    { to: '/user/statements', label: 'Statements', icon: ClipboardList },
  ],
  STAFF: [
    { to: '/staff', label: 'Dashboard', icon: LayoutDashboard },
    { to: '/staff/search-account', label: 'Search Account', icon: Search },
    { to: '/staff/deposit', label: 'Deposit Money', icon: Banknote },
    { to: '/staff/transactions', label: 'Transactions', icon: ClipboardList },
    { to: '/staff/tickets', label: 'Tickets', icon: MessageSquare },
    { to: '/staff/users', label: 'Users', icon: Users },
  ],
  MANAGER: [
    { to: '/manager', label: 'Dashboard', icon: Gauge },
    { to: '/manager/staff', label: 'Staff Management', icon: UserCog },
    { to: '/manager/accounts', label: 'Accounts', icon: Landmark },
    { to: '/manager/tickets', label: 'Tickets', icon: MessageSquare },
    { to: '/manager/reports', label: 'Reports', icon: ShieldCheck },
  ],
  ADMIN: [
    { to: '/admin', label: 'Dashboard', icon: Gauge },
    { to: '/admin/branches', label: 'Branch Management', icon: MapPin },
    { to: '/admin/managers', label: 'Managers', icon: UserCog },
    { to: '/admin/staff', label: 'Staff', icon: Users },
    { to: '/admin/users', label: 'Users', icon: UserPlus },
    { to: '/admin/audit-logs', label: 'Audit Logs', icon: ClipboardList },
  ],
};

const utilityLinks = [
  { to: '/about', label: 'About Bank', icon: Building2 },
  { to: '/contact', label: 'Contact', icon: PhoneCall },
];

export default function Sidebar({ collapsed, open, onNavigate }) {
  const { user } = useAuth();
  const links = linksByRole[user?.role] || [];

  return (
    <aside className={`sidebar ${collapsed ? 'collapsed' : ''} ${open ? 'open' : ''}`}>
      <nav>
        {links.map((link) => {
          const Icon = link.icon;
          return (
            <NavLink
              key={link.to}
              to={link.to}
              end
              onClick={onNavigate}
              className={({ isActive }) => `navLink ${isActive ? 'active' : ''}`}
            >
              <Icon size={18} />
              <span>{link.label}</span>
            </NavLink>
          );
        })}
      </nav>
      <div className="sidebarFooter">
        <span className="sidebarLabel">Bank Info</span>
        <nav>
          {utilityLinks.map((link) => {
            const Icon = link.icon;
            return (
              <NavLink
                key={link.to}
                to={link.to}
                end
                onClick={onNavigate}
                className={({ isActive }) => `navLink utilityLink ${isActive ? 'active' : ''}`}
              >
                <Icon size={18} />
                <span>{link.label}</span>
              </NavLink>
            );
          })}
        </nav>
      </div>
    </aside>
  );
}
