import { Banknote, ClipboardList, RefreshCw, ShieldCheck, Users } from 'lucide-react';
import { useEffect, useState } from 'react';
import { managerApi } from '../../api/managerApi.js';
import StatCard from '../../components/StatCard.jsx';
import { apiError, money, shortDate } from '../../utils/formatters.js';

export default function SystemOverview() {
  const [overview, setOverview] = useState(null);
  const [users, setUsers] = useState([]);
  const [accounts, setAccounts] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [error, setError] = useState('');

  const load = async () => {
    setError('');
    try {
      const [overviewData, userData, accountData, transactionData] = await Promise.all([
        managerApi.overview(),
        managerApi.users(),
        managerApi.accounts(),
        managerApi.transactions(),
      ]);
      setOverview(overviewData);
      setUsers(userData);
      setAccounts(accountData);
      setTransactions(transactionData);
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
          <h1>System Overview</h1>
          <p>All users, account balances, and transaction volume.</p>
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
          <StatCard label="Transactions" value={overview.totalTransactions} icon={ShieldCheck} tone="neutral" />
          <StatCard label="Balances" value={money(overview.totalBalances)} icon={Banknote} tone="green" />
        </div>
      )}
      <section className="splitGrid">
        <div className="panel">
          <h2>Users</h2>
          <div className="tableWrap compact">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Role</th>
                  <th>Created</th>
                </tr>
              </thead>
              <tbody>
                {users.map((user) => (
                  <tr key={user.id}>
                    <td>{user.username}</td>
                    <td>{user.role}</td>
                    <td>{shortDate(user.createdAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
        <div className="panel">
          <h2>Accounts</h2>
          <div className="tableWrap compact">
            <table>
              <thead>
                <tr>
                  <th>Account</th>
                  <th>Owner</th>
                  <th>Balance</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {accounts.map((account) => (
                  <tr key={account.id}>
                    <td>{account.accountNumber}</td>
                    <td>{account.ownerUsername}</td>
                    <td>{money(account.balance)}</td>
                    <td>{account.status}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </section>
      <section className="panel">
        <h2>Transaction Feed</h2>
        <div className="tableWrap">
          <table>
            <thead>
              <tr>
                <th>Type</th>
                <th>Amount</th>
                <th>Account</th>
                <th>Performed By</th>
                <th>Date</th>
              </tr>
            </thead>
            <tbody>
              {transactions.slice(0, 12).map((transaction) => (
                <tr key={transaction.id}>
                  <td>{transaction.type}</td>
                  <td className={Number(transaction.amount) < 0 ? 'negative' : 'positive'}>
                    {money(transaction.amount)}
                  </td>
                  <td>{transaction.accountNumber}</td>
                  <td>{transaction.performedBy}</td>
                  <td>{shortDate(transaction.timestamp)}</td>
                </tr>
              ))}
              {!transactions.length && (
                <tr>
                  <td colSpan="5">No transactions recorded.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
