import { RefreshCw } from 'lucide-react';
import { useEffect, useState } from 'react';
import { managerApi } from '../../api/managerApi.js';
import { apiError, shortDate } from '../../utils/formatters.js';

export default function AuditLogs() {
  const [logs, setLogs] = useState([]);
  const [error, setError] = useState('');

  const load = async () => {
    setError('');
    try {
      setLogs(await managerApi.auditLogs());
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
          <h1>Audit Logs</h1>
          <p>Authentication, staff actions, and financial operation records.</p>
        </div>
        <button className="ghostButton" type="button" onClick={load} title="Refresh">
          <RefreshCw size={18} />
          <span>Refresh</span>
        </button>
      </div>
      {error && <div className="errorBox">{error}</div>}
      <section className="panel">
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
              {logs.map((log) => (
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
