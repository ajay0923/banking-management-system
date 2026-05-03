import { useEffect, useMemo, useState } from 'react';
import { transactionApi } from '../../api/transactionApi.js';
import DataTable from '../../components/DataTable.jsx';
import Pagination from '../../components/Pagination.jsx';
import { useToast } from '../../context/ToastContext.jsx';
import { apiError, money, shortDate } from '../../utils/formatters.js';

export default function StaffTransactions() {
  const toast = useToast();
  const [rows, setRows] = useState([]);
  const [filters, setFilters] = useState({ type: '', from: '', to: '' });
  const [page, setPage] = useState(1);

  useEffect(() => {
    transactionApi.all().then(setRows).catch((err) => toast.error(apiError(err)));
  }, []);

  const filtered = useMemo(() => {
    return rows.filter((row) => {
      const timestamp = new Date(row.timestamp);
      if (filters.type && row.transactionType !== filters.type) {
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
  }, [rows, filters]);

  const perPage = 8;
  const totalPages = Math.max(1, Math.ceil(filtered.length / perPage));
  const pagedRows = filtered.slice((page - 1) * perPage, page * perPage);

  useEffect(() => {
    setPage(1);
  }, [filters]);

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Transactions</h1>
          <p>Full branch transaction list with filters.</p>
        </div>
      </div>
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
            Transaction Type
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
            { key: 'referenceId', label: 'Reference' },
          ]}
          rows={pagedRows}
        />
        <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
      </section>
    </div>
  );
}
