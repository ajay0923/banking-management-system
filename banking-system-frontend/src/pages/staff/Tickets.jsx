import { CheckCircle, CreditCard, Hand } from 'lucide-react';
import { useEffect, useState } from 'react';
import { cardApi } from '../../api/cardApi.js';
import { enquiryApi } from '../../api/enquiryApi.js';
import Badge from '../../components/Badge.jsx';
import DataTable from '../../components/DataTable.jsx';
import { useToast } from '../../context/ToastContext.jsx';
import { apiError, shortDate } from '../../utils/formatters.js';

export default function Tickets() {
  const toast = useToast();
  const [tickets, setTickets] = useState([]);
  const [pendingCards, setPendingCards] = useState([]);

  const load = async () => {
    try {
      const [ticketData, cardData] = await Promise.all([enquiryApi.tickets(), cardApi.pendingApprovals()]);
      setTickets(ticketData);
      setPendingCards(cardData);
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  useEffect(() => {
    load();
  }, []);

  const assign = async (ticketId) => {
    try {
      await enquiryApi.assign(ticketId);
      toast.success('Ticket assigned.');
      load();
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  const resolve = async (ticketId) => {
    const comments = window.prompt('Resolution comments');
    if (!comments) return;
    try {
      await enquiryApi.resolve(ticketId, comments);
      toast.success('Ticket resolved.');
      load();
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  const approveCard = async (cardId) => {
    try {
      await cardApi.approve(cardId);
      toast.success('Debit card approved.');
      load();
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Tickets</h1>
          <p>Assign service requests, resolve them, and approve pending card requests.</p>
        </div>
      </div>
      <section className="panel">
        <DataTable
          columns={[
            { key: 'enquiryRefId', label: 'Ticket ID' },
            { key: 'type', label: 'Type' },
            { key: 'status', label: 'Status', render: (row) => <Badge value={row.status} /> },
            { key: 'assignedStaff', label: 'Assigned' },
            {
              key: 'action',
              label: 'Action',
              render: (row) => (
                <div className="rowActions">
                  <button className="ghostButton" type="button" onClick={() => assign(row.id)} disabled={row.assignedStaff}>
                    <Hand size={16} /> {row.assignedStaff ? 'Assigned' : 'Assign to me'}
                  </button>
                  <button className="primaryButton" type="button" onClick={() => resolve(row.id)} disabled={row.status === 'CLOSED'}>
                    <CheckCircle size={16} /> Resolve
                  </button>
                </div>
              ),
            },
          ]}
          rows={tickets}
        />
      </section>
      <section className="panel">
        <div className="sectionHeader">
          <h2>Pending Debit Card Requests</h2>
          <p>Approve one active card request at a time for eligible customers.</p>
        </div>
        <DataTable
          columns={[
            { key: 'ownerName', label: 'Customer' },
            { key: 'accountNumber', label: 'Account' },
            { key: 'maskedNumber', label: 'Card' },
            { key: 'requestedAt', label: 'Requested', render: (row) => shortDate(row.requestedAt) },
            { key: 'status', label: 'Status', render: (row) => <Badge value={row.status} /> },
            {
              key: 'action',
              label: 'Action',
              render: (row) => (
                <button className="primaryButton" type="button" onClick={() => approveCard(row.id)}>
                  <CreditCard size={16} /> Approve
                </button>
              ),
            },
          ]}
          rows={pendingCards}
          empty="No pending debit card approvals."
        />
      </section>
    </div>
  );
}
