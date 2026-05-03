import { Mail, MapPin, Phone } from 'lucide-react';
import { useEffect, useState } from 'react';
import { publicApi } from '../../api/publicApi.js';

export default function Contact() {
  const [bank, setBank] = useState({ branches: [] });

  useEffect(() => {
    publicApi.bankInfo().then(setBank).catch(() => {});
  }, []);

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Contact Us</h1>
          <p>Get branch and support information for Internal Trust Bank.</p>
        </div>
      </div>
      <section className="splitGrid">
        <article className="panel contactCard">
          <div className="contactRow">
            <Mail size={18} />
            <div>
              <span>Email</span>
              <strong>{bank.email || 'internaltrustbank@inttbnk.com'}</strong>
            </div>
          </div>
          <div className="contactRow">
            <Phone size={18} />
            <div>
              <span>Phone</span>
              <strong>{bank.phoneNumber || '14142434910'}</strong>
            </div>
          </div>
          <div className="contactRow">
            <MapPin size={18} />
            <div>
              <span>Branch Network</span>
              <strong>{bank.branches?.length || 0} active locations listed</strong>
            </div>
          </div>
        </article>
        <article className="panel">
          <h2>Support Notes</h2>
          <div className="listStack">
            <div className="listRow">
              <div>
                <strong>Account Servicing</strong>
                <span>Use staff-assisted support for deposits, freezes, and account updates.</span>
              </div>
            </div>
            <div className="listRow">
              <div>
                <strong>Complaints & Enquiries</strong>
                <span>Raise tickets from the user portal and track assignment status in real time.</span>
              </div>
            </div>
            <div className="listRow">
              <div>
                <strong>Card Support</strong>
                <span>Debit card requests and block actions are available from the cards section.</span>
              </div>
            </div>
          </div>
        </article>
      </section>
    </div>
  );
}
