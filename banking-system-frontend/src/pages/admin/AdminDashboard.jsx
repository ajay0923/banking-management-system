import { Building2, ShieldCheck, Users } from 'lucide-react';
import { useEffect, useState } from 'react';
import { adminApi } from '../../api/adminApi.js';
import StatCard from '../../components/StatCard.jsx';

export default function AdminDashboard() {
  const [branches, setBranches] = useState([]);
  const [users, setUsers] = useState([]);

  useEffect(() => {
    adminApi.branches().then(setBranches).catch(() => {});
    adminApi.users().then(setUsers).catch(() => {});
  }, []);

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Admin Dashboard</h1>
          <p>All-branch control center for Internal Trust Bank.</p>
        </div>
      </div>
      <div className="statGrid">
        <StatCard label="Branches" value={branches.length} icon={Building2} tone="teal" />
        <StatCard label="Managers" value={users.filter((user) => user.role === 'MANAGER').length} icon={ShieldCheck} tone="green" />
        <StatCard label="Staff" value={users.filter((user) => user.role === 'STAFF').length} icon={Users} tone="amber" />
        <StatCard label="Users" value={users.filter((user) => user.role === 'USER').length} icon={Users} tone="neutral" />
      </div>
    </div>
  );
}
