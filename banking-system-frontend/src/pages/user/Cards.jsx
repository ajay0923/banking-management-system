import { CreditCard } from 'lucide-react';
import { useEffect, useState } from 'react';
import { cardApi } from '../../api/cardApi.js';
import Badge from '../../components/Badge.jsx';
import DataTable from '../../components/DataTable.jsx';
import { useToast } from '../../context/ToastContext.jsx';
import { apiError, shortDate } from '../../utils/formatters.js';

export default function Cards() {
  const toast = useToast();
  const [cards, setCards] = useState([]);
  const [loading, setLoading] = useState(false);
  const hasOpenCardRequest = cards.some((card) => ['ACTIVE', 'PENDING_APPROVAL'].includes(card.status));

  const load = async () => {
    setLoading(true);
    try {
      setCards(await cardApi.own());
    } catch (err) {
      toast.error(apiError(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const requestCard = async () => {
    try {
      await cardApi.request();
      toast.success('Debit card request submitted.');
      load();
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  const blockCard = async (cardId) => {
    try {
      await cardApi.block(cardId);
      toast.warning('Card blocked.');
      load();
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Cards</h1>
          <p>Request, monitor, and block debit cards for your active account.</p>
        </div>
        <button className="primaryButton" type="button" onClick={requestCard} disabled={loading || hasOpenCardRequest}>
          <CreditCard size={18} />
          {hasOpenCardRequest ? 'Card Already Active / Pending' : 'Request New Card'}
        </button>
      </div>
      {hasOpenCardRequest && <div className="successBox">Only one active or pending debit card can exist at a time.</div>}
      <section className="panel">
        <DataTable
          columns={[
            { key: 'maskedNumber', label: 'Card' },
            { key: 'cardType', label: 'Type' },
            { key: 'expire', label: 'Expiry', render: (row) => shortDate(row.expire) },
            { key: 'status', label: 'Status', render: (row) => <Badge value={row.status} /> },
            { key: 'requestedAt', label: 'Requested', render: (row) => shortDate(row.requestedAt) },
            {
              key: 'actions',
              label: 'Actions',
              render: (row) => (
                <button className="ghostButton" type="button" onClick={() => blockCard(row.id)} disabled={row.status !== 'ACTIVE'}>
                  Block Card
                </button>
              ),
            },
          ]}
          rows={cards}
          empty="No debit card requests found for this account."
        />
      </section>
    </div>
  );
}
