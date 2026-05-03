import { Pencil, Plus } from 'lucide-react';
import { useEffect, useState } from 'react';
import { adminApi } from '../../api/adminApi.js';
import Badge from '../../components/Badge.jsx';
import DataTable from '../../components/DataTable.jsx';
import Modal from '../../components/Modal.jsx';
import { useToast } from '../../context/ToastContext.jsx';
import { apiError } from '../../utils/formatters.js';

export default function BranchManagement() {
  const toast = useToast();
  const [branches, setBranches] = useState([]);
  const [form, setForm] = useState({ branch: '', branchCode: '', ifscCode: '', pincode: '', address: '', status: 'ACTIVE' });
  const [editingBranch, setEditingBranch] = useState(null);

  const load = async () => {
    try {
      setBranches(await adminApi.branches());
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
      await adminApi.createBranch(form);
      toast.success('Branch created.');
      setForm({ branch: '', branchCode: '', ifscCode: '', pincode: '', address: '', status: 'ACTIVE' });
      load();
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  const saveEdit = async () => {
    try {
      await adminApi.updateBranch(editingBranch.id, editingBranch);
      toast.success('Branch updated.');
      setEditingBranch(null);
      load();
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Branch Management</h1>
          <p>Add branches and review IFSC/location data.</p>
        </div>
      </div>
      <section className="splitGrid">
        <form className="panel formStack" onSubmit={create}>
          <h2>Add Branch</h2>
          <input placeholder="Branch name" value={form.branch} onChange={(event) => setForm({ ...form, branch: event.target.value })} required />
          <input placeholder="Branch code" value={form.branchCode} onChange={(event) => setForm({ ...form, branchCode: event.target.value })} required />
          <input placeholder="IFSC code" value={form.ifscCode} onChange={(event) => setForm({ ...form, ifscCode: event.target.value })} required />
          <input placeholder="Pincode" value={form.pincode} onChange={(event) => setForm({ ...form, pincode: event.target.value })} required />
          <textarea placeholder="Address" value={form.address} onChange={(event) => setForm({ ...form, address: event.target.value })} />
          <button className="primaryButton" type="submit">
            <Plus size={18} /> Add Branch
          </button>
        </form>
        <section className="panel">
          <h2>Branch List</h2>
          <DataTable
            columns={[
              { key: 'branch', label: 'Branch' },
              { key: 'branchCode', label: 'Code' },
              { key: 'ifscCode', label: 'IFSC' },
              { key: 'status', label: 'Status', render: (row) => <Badge value={row.status} /> },
              { key: 'pincode', label: 'Pincode' },
              {
                key: 'action',
                label: 'Action',
                render: (row) => (
                  <button className="ghostButton" type="button" onClick={() => setEditingBranch({ ...row })}>
                    <Pencil size={16} /> Edit
                  </button>
                ),
              },
            ]}
            rows={branches}
          />
        </section>
      </section>
      {editingBranch && (
        <Modal
          title="Edit Branch"
          onClose={() => setEditingBranch(null)}
          actions={
            <>
              <button className="ghostButton" type="button" onClick={() => setEditingBranch(null)}>
                Cancel
              </button>
              <button className="primaryButton" type="button" onClick={saveEdit}>
                Save Changes
              </button>
            </>
          }
        >
          <div className="formStack">
            <input value={editingBranch.branch} onChange={(event) => setEditingBranch({ ...editingBranch, branch: event.target.value })} />
            <input value={editingBranch.branchCode} onChange={(event) => setEditingBranch({ ...editingBranch, branchCode: event.target.value })} />
            <input value={editingBranch.ifscCode} onChange={(event) => setEditingBranch({ ...editingBranch, ifscCode: event.target.value })} />
            <input value={editingBranch.pincode} onChange={(event) => setEditingBranch({ ...editingBranch, pincode: event.target.value })} />
            <textarea value={editingBranch.address || ''} onChange={(event) => setEditingBranch({ ...editingBranch, address: event.target.value })} />
            <select value={editingBranch.status} onChange={(event) => setEditingBranch({ ...editingBranch, status: event.target.value })}>
              <option value="ACTIVE">ACTIVE</option>
              <option value="INACTIVE">INACTIVE</option>
            </select>
          </div>
        </Modal>
      )}
    </div>
  );
}
