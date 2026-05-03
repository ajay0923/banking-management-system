import { Send } from 'lucide-react';
import { useEffect, useState } from 'react';
import { enquiryApi } from '../../api/enquiryApi.js';
import Badge from '../../components/Badge.jsx';
import DataTable from '../../components/DataTable.jsx';
import { useToast } from '../../context/ToastContext.jsx';
import { apiError, shortDate } from '../../utils/formatters.js';

export default function ComplaintsEnquiries() {
  const toast = useToast();
  const [form, setForm] = useState({ type: 'COMPLAINT', description: '' });
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(false);

  const load = async () => {
    try {
      setRows(await enquiryApi.own());
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  useEffect(() => {
    load();
  }, []);

  const submit = async (event) => {
    event.preventDefault();
    setLoading(true);
    try {
      await enquiryApi.create(form);
      setForm({ type: 'COMPLAINT', description: '' });
      toast.success('Request submitted.');
      load();
    } catch (err) {
      toast.error(apiError(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Complaints / Enquiries</h1>
          <p>Raise a complaint, enquiry, or service ticket.</p>
        </div>
      </div>
      <section className="splitGrid">
        <form className="panel formStack" onSubmit={submit}>
          <h2>New Request</h2>
          <label>
            Type
            <select value={form.type} onChange={(event) => setForm({ ...form, type: event.target.value })}>
              <option value="COMPLAINT">Complaint</option>
              <option value="ENQUIRY">Enquiry</option>
              <option value="TICKET">Ticket</option>
            </select>
          </label>
          <label>
            Description
            <textarea value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} required />
          </label>
          <button className="primaryButton" type="submit" disabled={loading}>
            <Send size={18} />
            Submit
          </button>
        </form>
        <section className="panel">
          <h2>Submitted Requests</h2>
          <DataTable
            columns={[
              { key: 'refId', label: 'Ref ID' },
              { key: 'type', label: 'Type' },
              { key: 'status', label: 'Status', render: (row) => <Badge value={row.status} /> },
              { key: 'createdAt', label: 'Created', render: (row) => shortDate(row.createdAt) },
            ]}
            rows={rows}
          />
        </section>
      </section>
    </div>
  );
}
