import { Banknote, ClipboardList, MessageSquare, Users } from 'lucide-react';
import { useEffect, useState } from 'react';
import { enquiryApi } from '../../api/enquiryApi.js';
import { managerApi } from '../../api/managerApi.js';
import StatCard from '../../components/StatCard.jsx';
import { money } from '../../utils/formatters.js';

export default function Reports() {
  const [overview, setOverview] = useState(null);
  const [tickets, setTickets] = useState([]);

  useEffect(() => {
    managerApi.overview().then(setOverview).catch(() => {});
    enquiryApi.tickets().then(setTickets).catch(() => {});
  }, []);

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Reports</h1>
          <p>Operational totals for transactions, accounts, tickets, and users.</p>
        </div>
      </div>
      <div className="statGrid">
        <StatCard label="Total Transactions" value={overview?.totalTransactions || 0} icon={ClipboardList} tone="teal" />
        <StatCard label="Active Accounts" value={overview?.activeAccounts || 0} icon={Banknote} tone="green" />
        <StatCard label="Open Tickets" value={tickets.filter((ticket) => ticket.status !== 'CLOSED').length} icon={MessageSquare} tone="amber" />
        <StatCard label="Total Balances" value={money(overview?.totalBalances || 0)} icon={Users} tone="neutral" />
      </div>
    </div>
  );
}
