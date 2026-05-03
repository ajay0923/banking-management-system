import { Banknote, ClipboardList, CreditCard, FileText, MessageSquare, Plus, RefreshCw, Send } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { userApi } from '../../api/userApi.js';
import Badge from '../../components/Badge.jsx';
import StatCard from '../../components/StatCard.jsx';
import { apiError, money, shortDate } from '../../utils/formatters.js';

export default function UserDashboard() {
  const [account, setAccount] = useState(null);
  const [transactions, setTransactions] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    setError('');
    try {
      const [accountData, transactionData] = await Promise.all([
        userApi.myAccount().catch(() => null),
        userApi.transactions().catch(() => []),
      ]);
      setAccount(accountData);
      setTransactions(transactionData);
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const createAccount = async () => {
    setError('');
    try {
      const data = await userApi.createAccount();
      setAccount(data);
    } catch (err) {
      setError(apiError(err));
    }
  };

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>User Dashboard</h1>
          <p>Personal balance, transfers, and transaction history.</p>
        </div>
        <button className="ghostButton" type="button" onClick={load} title="Refresh">
          <RefreshCw size={18} />
          <span>Refresh</span>
        </button>
      </div>

      {error && <div className="errorBox">{error}</div>}

      {!loading && !account && (
        <section className="emptyState">
          <h2>No account yet</h2>
          <p>Create your active account before making withdrawals or transfers.</p>
          <button className="primaryButton" type="button" onClick={createAccount}>
            <Plus size={18} />
            <span>Create account</span>
          </button>
        </section>
      )}

      {account && (
        <>
          {account.status === 'FROZEN' && <div className="errorBox">Your account is frozen. Please contact support.</div>}
          <div className="statGrid">
            <StatCard label="Balance" value={money(account.balance)} icon={Banknote} tone="green" />
            <StatCard label="Status" value={account.status} icon={ClipboardList} tone="amber" />
            <StatCard label="Account" value={account.accountNumber} icon={Send} tone="teal" />
            <StatCard label="IFSC" value={account.ifscCode || '-'} icon={FileText} tone="neutral" />
          </div>

          <section className="panel">
            <div className="sectionHeader">
              <h2>Account Snapshot</h2>
              <Badge value={account.status} />
            </div>
            <div className="detailGrid">
              <div>
                <span>Branch</span>
                <strong>{account.branchName || '-'}</strong>
              </div>
              <div>
                <span>IFSC</span>
                <strong>{account.ifscCode || '-'}</strong>
              </div>
              <div>
                <span>Available Balance</span>
                <strong>{money(account.balance)}</strong>
              </div>
              <div>
                <span>Transfer Status</span>
                <strong>{account.status === 'ACTIVE' ? 'Enabled' : 'Restricted'}</strong>
              </div>
            </div>
          </section>

          <div className="quickActions">
            <Link className="actionTile" to="/user/transfer">
              <Send size={20} /> Transfer Money
            </Link>
            <Link className="actionTile" to="/user/statements">
              <FileText size={20} /> View Statement
            </Link>
            <Link className="actionTile" to="/user/enquiries">
              <MessageSquare size={20} /> Raise Complaint
            </Link>
            <Link className="actionTile" to="/user/cards">
              <CreditCard size={20} /> Request Debit Card
            </Link>
          </div>

          <section className="panel">
            <div className="sectionHeader">
              <h2>Recent Transactions</h2>
              <Link to="/user/transactions">View all</Link>
            </div>
            <div className="tableWrap">
              <table>
                <thead>
                  <tr>
                <th>Type</th>
                <th>Amount</th>
                <th>Date</th>
                <th>Note</th>
              </tr>
            </thead>
            <tbody>
                  {transactions.slice(0, 5).map((transaction) => (
                    <tr key={transaction.id}>
                      <td>{transaction.type}</td>
                      <td className={Number(transaction.amount) < 0 ? 'negative' : 'positive'}>
                        {money(transaction.amount)}
                      </td>
                      <td>{shortDate(transaction.timestamp)}</td>
                      <td>{transaction.description}</td>
                    </tr>
                  ))}
                  {!transactions.length && (
                    <tr>
                      <td colSpan="4">No transactions recorded.</td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </section>
        </>
      )}
    </div>
  );
}
