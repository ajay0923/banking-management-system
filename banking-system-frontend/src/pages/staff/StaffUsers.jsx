import { useEffect, useMemo, useState } from 'react';
import { staffApi } from '../../api/staffApi.js';
import DataTable from '../../components/DataTable.jsx';
import { useToast } from '../../context/ToastContext.jsx';
import { apiError } from '../../utils/formatters.js';

export default function StaffUsers() {
  const toast = useToast();
  const [rows, setRows] = useState([]);
  const [search, setSearch] = useState('');

  useEffect(() => {
    staffApi.users('USER').then(setRows).catch((err) => toast.error(apiError(err)));
  }, []);

  const filtered = useMemo(() => {
    return rows.filter((row) => {
      const searchText = `${row.name || ''} ${row.username || ''} ${row.phoneNumber || ''}`.toLowerCase();
      return search ? searchText.includes(search.toLowerCase()) : true;
    });
  }, [rows, search]);

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Users</h1>
          <p>Customer users visible to staff operations.</p>
        </div>
        <input
          className="tableSearch"
          placeholder="Search users"
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
      </div>
      <section className="panel">
        <DataTable
          columns={[
            { key: 'name', label: 'Name' },
            { key: 'username', label: 'Username' },
            { key: 'phoneNumber', label: 'Phone' },
            { key: 'branchName', label: 'Branch' },
          ]}
          rows={filtered}
        />
      </section>
    </div>
  );
}
