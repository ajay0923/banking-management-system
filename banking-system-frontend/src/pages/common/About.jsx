import { Mail, Phone } from 'lucide-react';
import { useEffect, useState } from 'react';
import { publicApi } from '../../api/publicApi.js';
import DataTable from '../../components/DataTable.jsx';

export default function About() {
  const [bank, setBank] = useState({ branches: [] });

  useEffect(() => {
    publicApi.bankInfo().then(setBank).catch(() => {});
  }, []);

  return (
    <div className="pageStack">
      <div className="heroBand">
        <h1>{bank.name || 'INTERNAL TRUST BANK'}</h1>
        <p>Secure branch banking, digital cards, account servicing, and responsive support under one trusted workspace.</p>
        <div className="heroContact">
          <span>
            <Mail size={16} /> {bank.email}
          </span>
          <span>
            <Phone size={16} /> {bank.phoneNumber}
          </span>
        </div>
      </div>
      <div className="statGrid">
        <article className="statCard teal">
          <div>
            <span>Branch Network</span>
            <strong>{bank.branches?.length || 0}</strong>
          </div>
        </article>
        <article className="statCard green">
          <div>
            <span>Customer Support</span>
            <strong>Multi-Level Support</strong>
          </div>
        </article>
        <article className="statCard amber">
          <div>
            <span>Security Model</span>
            <strong>Bank-Grade Security</strong>
          </div>
        </article>
        <article className="statCard neutral">
          <div>
            <span>Digital Services</span>
            <strong>Cards, Tickets, Others</strong>
          </div>
        </article>
      </div>
      <section className="panel">
        <h2>Branches</h2>
        <DataTable
          columns={[
            { key: 'branch', label: 'Branch' },
            { key: 'branchCode', label: 'Code' },
            { key: 'ifscCode', label: 'IFSC' },
            { key: 'pincode', label: 'Pincode' },
            { key: 'address', label: 'Address' },
          ]}
          rows={bank.branches || []}
        />
      </section>
    </div>
  );
}
