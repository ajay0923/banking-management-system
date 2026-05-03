import { Banknote, ClipboardList, CreditCard, MessageSquare, RefreshCw, Users } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { cardApi } from '../../api/cardApi.js';
import { enquiryApi } from '../../api/enquiryApi.js';
import { staffApi } from '../../api/staffApi.js';
import StatCard from '../../components/StatCard.jsx';
import { apiError, money, shortDate } from '../../utils/formatters.js';

export default function StaffDashboard() {
  const [users, setUsers] = useState([]);
  const [accounts, setAccounts] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [tickets, setTickets] = useState([]);
  const [pendingCards, setPendingCards] = useState([]);
  const [error, setError] = useState('');

  const load = async () => {
    setError('');
    try {
      const [userData, accountData, transactionData, ticketData, cardData] = await Promise.all([
        staffApi.users(),
        staffApi.accounts(),
        staffApi.transactions(),
        enquiryApi.tickets(),
        cardApi.pendingApprovals(),
      ]);
      setUsers(userData);
      setAccounts(accountData);
      setTransactions(transactionData);
      setTickets(ticketData);
      setPendingCards(cardData);
    } catch (err) {
      setError(apiError(err));
    }
  };

  useEffect(() => {
    load();
  }, []);

  const totalBalances = accounts.reduce((sum, account) => sum + Number(account.balance || 0), 0);

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Staff Dashboard</h1>
          <p>Customer accounts, deposits, freezes, and transaction visibility.</p>
        </div>
        <button className="ghostButton" type="button" onClick={load} title="Refresh">
          <RefreshCw size={18} />
          <span>Refresh</span>
        </button>
      </div>
      {error && <div className="errorBox">{error}</div>}
      <div className="statGrid">
        <StatCard label="Users" value={users.length} icon={Users} tone="teal" />
        <StatCard label="Accounts" value={accounts.length} icon={ClipboardList} tone="amber" />
        <StatCard label="Open Tickets" value={tickets.filter((ticket) => ticket.status !== 'CLOSED').length} icon={MessageSquare} tone="neutral" />
        <StatCard label="Card Requests" value={pendingCards.length} icon={CreditCard} tone="amber" />
        <StatCard label="Balances" value={money(totalBalances)} icon={Banknote} tone="green" />
      </div>
      <section className="panel">
        <div className="sectionHeader">
          <h2>Latest Transactions</h2>
          <Link to="/staff/deposit">New deposit</Link>
        </div>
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
              {transactions.slice(0, 7).map((transaction) => (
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
      <section className="panel">
        <div className="sectionHeader">
          <h2>Pending Service Queue</h2>
          <Link to="/staff/tickets">Review tickets and card approvals</Link>
        </div>
        <div className="detailGrid">
          <div>
            <span>Tickets waiting</span>
            <strong>{tickets.filter((ticket) => ticket.status === 'OPEN').length}</strong>
          </div>
          <div>
            <span>Cards pending</span>
            <strong>{pendingCards.length}</strong>
          </div>
          <div>
            <span>Latest ticket</span>
            <strong>{tickets[0]?.enquiryRefId || '-'}</strong>
          </div>
          <div>
            <span>Latest card request</span>
            <strong>{pendingCards[0]?.maskedNumber || '-'}</strong>
          </div>
        </div>
      </section>
    </div>
  );
}
