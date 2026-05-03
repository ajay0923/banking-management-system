import { Banknote, ClipboardList, RefreshCw, ShieldCheck, Users } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { managerApi } from '../../api/managerApi.js';
import StatCard from '../../components/StatCard.jsx';
import { apiError, money, shortDate } from '../../utils/formatters.js';

export default function ManagerDashboard() {
  const [overview, setOverview] = useState(null);
  const [logs, setLogs] = useState([]);
  const [error, setError] = useState('');

  const load = async () => {
    setError('');
    try {
      const [overviewData, logData] = await Promise.all([managerApi.overview(), managerApi.auditLogs()]);
      setOverview(overviewData);
      setLogs(logData);
    } catch (err) {
      setError(apiError(err));
    }
  };

  useEffect(() => {
    load();
  }, []);

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Manager Dashboard</h1>
          <p>System totals and staff activity monitoring.</p>
        </div>
        <button className="ghostButton" type="button" onClick={load} title="Refresh">
          <RefreshCw size={18} />
          <span>Refresh</span>
        </button>
      </div>
      {error && <div className="errorBox">{error}</div>}
      {overview && (
        <div className="statGrid">
          <StatCard label="Users" value={overview.totalUsers} icon={Users} tone="teal" />
          <StatCard label="Accounts" value={overview.totalAccounts} icon={ClipboardList} tone="amber" />
          <StatCard label="Active" value={overview.activeAccounts} icon={ShieldCheck} tone="green" />
          <StatCard label="Balances" value={money(overview.totalBalances)} icon={Banknote} tone="neutral" />
        </div>
      )}
      <section className="panel">
        <div className="sectionHeader">
          <h2>Recent Audit Logs</h2>
          <Link to="/manager/audit-logs">View all</Link>
        </div>
        <div className="tableWrap">
          <table>
            <thead>
              <tr>
                <th>Actor</th>
                <th>Role</th>
                <th>Action</th>
                <th>Details</th>
                <th>Date</th>
              </tr>
            </thead>
            <tbody>
              {logs.slice(0, 8).map((log) => (
                <tr key={log.id}>
                  <td>{log.actorUsername}</td>
                  <td>{log.actorRole}</td>
                  <td>{log.action}</td>
                  <td>{log.details}</td>
                  <td>{shortDate(log.timestamp)}</td>
                </tr>
              ))}
              {!logs.length && (
                <tr>
                  <td colSpan="5">No audit activity recorded.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
