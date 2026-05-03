import { RefreshCw } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { userApi } from '../../api/userApi.js';
import DataTable from '../../components/DataTable.jsx';
import Pagination from '../../components/Pagination.jsx';
import { apiError, money, shortDate } from '../../utils/formatters.js';

export default function MyTransactions() {
  const [transactions, setTransactions] = useState([]);
  const [error, setError] = useState('');
  const [filters, setFilters] = useState({ from: '', to: '', type: '' });
  const [page, setPage] = useState(1);

  const load = async () => {
    setError('');
    try {
      setTransactions(await userApi.transactions());
    } catch (err) {
      setError(apiError(err));
    }
  };

  useEffect(() => {
    load();
  }, []);

  const filtered = useMemo(() => {
    return transactions.filter((transaction) => {
      const timestamp = new Date(transaction.timestamp);
      if (filters.type && transaction.transactionType !== filters.type) {
        return false;
      }
      if (filters.from && timestamp < new Date(`${filters.from}T00:00:00`)) {
        return false;
      }
      if (filters.to && timestamp > new Date(`${filters.to}T23:59:59`)) {
        return false;
      }
      return true;
    });
  }, [transactions, filters]);

  const perPage = 8;
  const totalPages = Math.max(1, Math.ceil(filtered.length / perPage));
  const rows = filtered.slice((page - 1) * perPage, page * perPage);

  useEffect(() => {
    setPage(1);
  }, [filters]);

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>My Transactions</h1>
          <p>Signed balance movements for your account.</p>
        </div>
        <button className="ghostButton" type="button" onClick={load} title="Refresh">
          <RefreshCw size={18} />
          <span>Refresh</span>
        </button>
      </div>
      {error && <div className="errorBox">{error}</div>}
      <section className="panel">
        <div className="filterBar">
          <label>
            From
            <input type="date" value={filters.from} onChange={(event) => setFilters({ ...filters, from: event.target.value })} />
          </label>
          <label>
            To
            <input type="date" value={filters.to} onChange={(event) => setFilters({ ...filters, to: event.target.value })} />
          </label>
          <label>
            Type
            <select value={filters.type} onChange={(event) => setFilters({ ...filters, type: event.target.value })}>
              <option value="">All</option>
              <option value="DEBIT">DEBIT</option>
              <option value="CREDIT">CREDIT</option>
            </select>
          </label>
        </div>
        <DataTable
          columns={[
            { key: 'timestamp', label: 'Date', render: (row) => shortDate(row.timestamp) },
            { key: 'transactionType', label: 'Type' },
            { key: 'amount', label: 'Amount', render: (row) => money(row.amount) },
            { key: 'balanceAfterTransaction', label: 'Balance After', render: (row) => money(row.balanceAfterTransaction) },
            { key: 'referenceId', label: 'Reference ID' },
          ]}
          rows={rows}
        />
        <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
      </section>
    </div>
  );
}
