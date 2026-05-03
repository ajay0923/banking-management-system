import { Download } from 'lucide-react';
import { useState } from 'react';
import { transactionApi } from '../../api/transactionApi.js';
import { useToast } from '../../context/ToastContext.jsx';
import { apiError } from '../../utils/formatters.js';

export default function Statements() {
  const toast = useToast();
  const [range, setRange] = useState({ from: '', to: '' });
  const [loading, setLoading] = useState(false);
  const [generatedBlob, setGeneratedBlob] = useState(null);

  const fileName = `account-statement${range.from || range.to ? `-${range.from || 'start'}-${range.to || 'end'}` : ''}.csv`;

  const downloadBlob = (blob) => {
    const url = window.URL.createObjectURL(new Blob([blob]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', fileName);
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  };

  const download = () => {
    if (!generatedBlob) {
      toast.warning('Generate the statement first.');
      return;
    }
    downloadBlob(generatedBlob);
    toast.success('Statement downloaded.');
  };

  const generate = async () => {
    setLoading(true);
    try {
      const response = await transactionApi.statement(range);
      setGeneratedBlob(response.data);
      toast.success('Statement file prepared. You can download it now.');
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
          <h1>Statements</h1>
          <p>Generate and download your account statement.</p>
        </div>
      </div>
      <section className="panel narrowPanel formStack">
        <label>
          From
          <input
            type="date"
            value={range.from}
            onChange={(event) => {
              setGeneratedBlob(null);
              setRange({ ...range, from: event.target.value });
            }}
          />
        </label>
        <label>
          To
          <input
            type="date"
            value={range.to}
            onChange={(event) => {
              setGeneratedBlob(null);
              setRange({ ...range, to: event.target.value });
            }}
          />
        </label>
        <p>Statements are generated as CSV files and respect the selected date range.</p>
        <button className="ghostButton" type="button" onClick={generate} disabled={loading}>
          {loading ? 'Preparing' : 'Generate Statement'}
        </button>
        <button className="primaryButton" type="button" onClick={download} disabled={loading || !generatedBlob}>
          <Download size={18} />
          {loading ? 'Generating' : 'Download Statement'}
        </button>
      </section>
    </div>
  );
}
