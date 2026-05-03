import { Eye, Pencil, Trash2, UserPlus } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { adminApi } from '../../api/adminApi.js';
import ConfirmDialog from '../../components/ConfirmDialog.jsx';
import DataTable from '../../components/DataTable.jsx';
import Modal from '../../components/Modal.jsx';
import { useToast } from '../../context/ToastContext.jsx';
import { apiError } from '../../utils/formatters.js';

export default function PeopleModule({ role, title }) {
  const toast = useToast();
  const [rows, setRows] = useState([]);
  const [branches, setBranches] = useState([]);
  const [filters, setFilters] = useState({ search: '', branchId: '' });
  const [form, setForm] = useState({
    role,
    username: '',
    password: '',
    name: '',
    email: '',
    phoneNumber: '',
    branchId: '',
    status: 'ACTIVE',
  });
  const [editingUser, setEditingUser] = useState(null);
  const [activity, setActivity] = useState(null);
  const [deletingUser, setDeletingUser] = useState(null);
  const canCreate = role !== 'USER';

  const load = async () => {
    try {
      const [users, branchData] = await Promise.all([adminApi.users(role), adminApi.branches()]);
      setRows(users);
      setBranches(branchData);
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  useEffect(() => {
    load();
  }, [role]);

  const create = async (event) => {
    event.preventDefault();
    try {
      await adminApi.createUser({ ...form, role, branchId: form.branchId ? Number(form.branchId) : null });
      toast.success(`${title} created.`);
      setForm({ role, username: '', password: '', name: '', email: '', phoneNumber: '', branchId: '', status: 'ACTIVE' });
      load();
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  const filteredRows = useMemo(() => {
    return rows.filter((row) => {
      const searchText = `${row.name || ''} ${row.username || ''} ${row.phoneNumber || ''}`.toLowerCase();
      if (filters.search && !searchText.includes(filters.search.toLowerCase())) {
        return false;
      }
      if (filters.branchId && String(row.branchId) !== String(filters.branchId)) {
        return false;
      }
      return true;
    });
  }, [rows, filters]);

  const openActivity = async (userId) => {
    try {
      setActivity(await adminApi.userActivity(userId));
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  const saveEdit = async () => {
    try {
      await adminApi.updateUser(editingUser.id, {
        ...editingUser,
        branchId: editingUser.branchId ? Number(editingUser.branchId) : null,
      });
      toast.success(`${title.slice(0, -1)} updated.`);
      setEditingUser(null);
      load();
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  const deleteUser = async () => {
    try {
      await adminApi.deleteUser(deletingUser.id);
      toast.warning(`${deletingUser.username} removed.`);
      setDeletingUser(null);
      load();
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>{title}</h1>
          <p>Admin all-branch {title.toLowerCase()} module.</p>
        </div>
      </div>
      <section className="splitGrid">
        {canCreate ? (
          <form className="panel formStack" onSubmit={create}>
            <h2>Add {title.slice(0, -1)}</h2>
            <input placeholder="Name" value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} />
            <input placeholder="Username" value={form.username} onChange={(event) => setForm({ ...form, username: event.target.value })} required />
            <input placeholder="Email" value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} />
            <input placeholder="Phone" value={form.phoneNumber} onChange={(event) => setForm({ ...form, phoneNumber: event.target.value })} />
            <input type="password" placeholder="Password" value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} required />
            <select value={form.branchId} onChange={(event) => setForm({ ...form, branchId: event.target.value })}>
              <option value="">Select branch</option>
              {branches.map((branch) => (
                <option key={branch.id} value={branch.id}>
                  {branch.branch}
                </option>
              ))}
            </select>
            <button className="primaryButton" type="submit">
              <UserPlus size={18} /> Add {title.slice(0, -1)}
            </button>
          </form>
        ) : (
          <section className="panel">
            <h2>User Management</h2>
            <p>Portal users are self-registered. Admins can filter, review, and inspect activity here.</p>
          </section>
        )}
        <section className="panel">
          <div className="sectionHeader">
            <h2>{title} List</h2>
            <div className="filterInline">
              <input
                placeholder="Search by name, username, phone"
                value={filters.search}
                onChange={(event) => setFilters({ ...filters, search: event.target.value })}
              />
              <select value={filters.branchId} onChange={(event) => setFilters({ ...filters, branchId: event.target.value })}>
                <option value="">All branches</option>
                {branches.map((branch) => (
                  <option key={branch.id} value={branch.id}>
                    {branch.branch}
                  </option>
                ))}
              </select>
            </div>
          </div>
          <DataTable
            columns={[
              { key: 'name', label: 'Name' },
              { key: 'username', label: 'Username' },
              { key: 'phoneNumber', label: 'Phone' },
              { key: 'status', label: 'Status' },
              { key: 'branchName', label: 'Branch' },
              {
                key: 'actions',
                label: 'Actions',
                render: (row) => (
                  <div className="rowActions">
                    <button className="ghostButton" type="button" onClick={() => openActivity(row.id)}>
                      <Eye size={16} /> Activity
                    </button>
                    <button className="ghostButton" type="button" onClick={() => setEditingUser({ ...row, branchId: row.branchId || '' })}>
                      <Pencil size={16} /> Edit
                    </button>
                    <button className="dangerButton" type="button" onClick={() => setDeletingUser(row)}>
                      <Trash2 size={16} /> Delete
                    </button>
                  </div>
                ),
              },
            ]}
            rows={filteredRows}
          />
        </section>
      </section>
      {editingUser && (
        <Modal
          title={`Edit ${title.slice(0, -1)}`}
          onClose={() => setEditingUser(null)}
          actions={
            <>
              <button className="ghostButton" type="button" onClick={() => setEditingUser(null)}>
                Cancel
              </button>
              <button className="primaryButton" type="button" onClick={saveEdit}>
                Save Changes
              </button>
            </>
          }
        >
          <div className="formStack">
            <input value={editingUser.name || ''} onChange={(event) => setEditingUser({ ...editingUser, name: event.target.value })} />
            <input value={editingUser.username || ''} onChange={(event) => setEditingUser({ ...editingUser, username: event.target.value })} />
            <input value={editingUser.email || ''} onChange={(event) => setEditingUser({ ...editingUser, email: event.target.value })} />
            <input value={editingUser.phoneNumber || ''} onChange={(event) => setEditingUser({ ...editingUser, phoneNumber: event.target.value })} />
            <input placeholder="New password (optional)" value={editingUser.password || ''} onChange={(event) => setEditingUser({ ...editingUser, password: event.target.value })} />
            <select value={editingUser.branchId || ''} onChange={(event) => setEditingUser({ ...editingUser, branchId: event.target.value })}>
              <option value="">Select branch</option>
              {branches.map((branch) => (
                <option key={branch.id} value={branch.id}>
                  {branch.branch}
                </option>
              ))}
            </select>
            <select value={editingUser.status || 'ACTIVE'} onChange={(event) => setEditingUser({ ...editingUser, status: event.target.value })}>
              <option value="ACTIVE">ACTIVE</option>
              <option value="INACTIVE">INACTIVE</option>
            </select>
          </div>
        </Modal>
      )}
      {activity && (
        <Modal title="Activity Summary" onClose={() => setActivity(null)}>
          <div className="formStack">
            <div className="detailGrid">
              <div>
                <span>User</span>
                <strong>{activity.user?.name || activity.user?.username}</strong>
              </div>
              <div>
                <span>Role</span>
                <strong>{activity.user?.role}</strong>
              </div>
              <div>
                <span>Branch</span>
                <strong>{activity.user?.branchName || '-'}</strong>
              </div>
              <div>
                <span>Account</span>
                <strong>{activity.account?.accountNumber || 'No linked account'}</strong>
              </div>
            </div>
            <DataTable
              columns={[
                { key: 'timestamp', label: 'Date', render: (row) => new Date(row.timestamp).toLocaleString() },
                { key: 'transactionType', label: 'Type' },
                { key: 'amount', label: 'Amount' },
                { key: 'referenceId', label: 'Reference' },
              ]}
              rows={activity.recentTransactions || []}
            />
          </div>
        </Modal>
      )}
      {deletingUser && (
        <ConfirmDialog
          title={`Delete ${deletingUser.username}?`}
          message="This will remove the user record if no active bank account is linked."
          confirmLabel="Delete User"
          onCancel={() => setDeletingUser(null)}
          onConfirm={deleteUser}
        />
      )}
    </div>
  );
}
