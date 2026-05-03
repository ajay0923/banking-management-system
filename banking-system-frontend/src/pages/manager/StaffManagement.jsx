import { Eye, Pencil, Trash2, UserPlus } from 'lucide-react';
import { useEffect, useState } from 'react';
import { managerApi } from '../../api/managerApi.js';
import ConfirmDialog from '../../components/ConfirmDialog.jsx';
import DataTable from '../../components/DataTable.jsx';
import Modal from '../../components/Modal.jsx';
import { useToast } from '../../context/ToastContext.jsx';
import { apiError } from '../../utils/formatters.js';

export default function StaffManagement() {
  const toast = useToast();
  const [rows, setRows] = useState([]);
  const [form, setForm] = useState({ username: '', password: '', role: 'STAFF', name: '', email: '', phoneNumber: '' });
  const [editingUser, setEditingUser] = useState(null);
  const [activity, setActivity] = useState(null);
  const [deletingUser, setDeletingUser] = useState(null);

  const load = async () => {
    try {
      setRows(await managerApi.staff());
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  useEffect(() => {
    load();
  }, []);

  const create = async (event) => {
    event.preventDefault();
    try {
      await managerApi.createStaff(form);
      toast.success('Staff created.');
      setForm({ username: '', password: '', role: 'STAFF', name: '', email: '', phoneNumber: '' });
      load();
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  const saveEdit = async () => {
    try {
      await managerApi.updateStaff(editingUser.id, editingUser);
      toast.success('Staff record updated.');
      setEditingUser(null);
      load();
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  const deleteStaff = async () => {
    try {
      await managerApi.deleteStaff(deletingUser.id);
      toast.warning('Staff record deleted.');
      setDeletingUser(null);
      load();
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  const openActivity = async (userId) => {
    try {
      setActivity(await managerApi.staffActivity(userId));
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Staff Management</h1>
          <p>Add, review, and manage branch staff.</p>
        </div>
      </div>
      <section className="splitGrid">
        <form className="panel formStack" onSubmit={create}>
          <h2>Add Staff</h2>
          <input placeholder="Name" value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} />
          <input placeholder="Username" value={form.username} onChange={(event) => setForm({ ...form, username: event.target.value })} required />
          <input placeholder="Email" value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} />
          <input placeholder="Phone" value={form.phoneNumber} onChange={(event) => setForm({ ...form, phoneNumber: event.target.value })} />
          <input type="password" placeholder="Password" value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} required />
          <button className="primaryButton" type="submit">
            <UserPlus size={18} /> Add Staff
          </button>
        </form>
        <section className="panel">
          <h2>Staff</h2>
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
                    <button className="ghostButton" type="button" onClick={() => setEditingUser({ ...row, status: row.status || 'ACTIVE' })}>
                      <Pencil size={16} /> Edit
                    </button>
                    <button className="dangerButton" type="button" onClick={() => setDeletingUser(row)}>
                      <Trash2 size={16} /> Delete
                    </button>
                  </div>
                ),
              },
            ]}
            rows={rows.filter((row) => row.role === 'STAFF')}
          />
        </section>
      </section>
      {editingUser && (
        <Modal
          title="Edit Staff"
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
          </div>
        </Modal>
      )}
      {activity && (
        <Modal title="Staff Activity" onClose={() => setActivity(null)}>
          <div className="formStack">
            <div className="detailGrid">
              <div>
                <span>Staff</span>
                <strong>{activity.user?.name || activity.user?.username}</strong>
              </div>
              <div>
                <span>Branch</span>
                <strong>{activity.user?.branchName || '-'}</strong>
              </div>
              <div>
                <span>Linked Account</span>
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
          message="This removes the staff login if no account is linked."
          confirmLabel="Delete Staff"
          onCancel={() => setDeletingUser(null)}
          onConfirm={deleteStaff}
        />
      )}
    </div>
  );
}
