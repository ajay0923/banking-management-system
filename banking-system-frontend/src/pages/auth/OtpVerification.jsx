import { useEffect, useRef, useState } from 'react';
import { otpApi } from '../../api/otpApi.js';
import { apiError } from '../../utils/formatters.js';

function shortRef(value) {
  if (!value) return '';
  return `${value.slice(0, 4)}-${value.slice(4)}`;
}

export default function OtpVerification() {
  const [mobileNumber, setMobileNumber] = useState('');
  const [email, setEmail] = useState('');
  const [otpUid, setOtpUid] = useState('');
  const [digits, setDigits] = useState(Array(6).fill(''));
  const [seconds, setSeconds] = useState(300);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const refs = useRef([]);

  useEffect(() => {
    const timer = window.setInterval(() => setSeconds((value) => Math.max(0, value - 1)), 1000);
    return () => window.clearInterval(timer);
  }, []);

  const sendOtp = async () => {
    setError('');
    setLoading(true);
    try {
      const response = await otpApi.send({ mobileNumber, email, purpose: 'Verification' });
      setOtpUid(response.otpUid);
      setSeconds(
        response.expiresAt ? Math.max(0, Math.floor((new Date(response.expiresAt).getTime() - Date.now()) / 1000)) : 300
      );
      setMessage(`OTP sent. Reference ${shortRef(response.otpUid)}`);
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  };

  const verify = async () => {
    setError('');
    setLoading(true);
    try {
      const response = await otpApi.verify({ mobileNumber, otpUid, otp: digits.join('') });
      setMessage(response.message);
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  };

  const updateDigit = (index, value) => {
    const next = [...digits];
    next[index] = value.slice(-1).replace(/\D/g, '');
    setDigits(next);
    if (next[index] && refs.current[index + 1]) {
      refs.current[index + 1].focus();
    }
  };

  return (
    <main className="authScreen">
      <section className="authPanel">
        <h1>OTP Verification</h1>
        <p>Reference ID appears here and in the email when mail is enabled.</p>
        <div className="formStack">
          <label>
            Mobile number
            <input value={mobileNumber} onChange={(event) => setMobileNumber(event.target.value)} />
          </label>
          <label>
            Email
            <input value={email} onChange={(event) => setEmail(event.target.value)} />
          </label>
          <button className="primaryButton" type="button" onClick={sendOtp} disabled={!mobileNumber}>
            {loading ? 'Sending OTP' : 'Send OTP'}
          </button>
          {otpUid && <span className="refPill">OTP Ref: {shortRef(otpUid)}</span>}
          <div className="otpBoxes">
            {digits.map((digit, index) => (
              <input
                key={index}
                ref={(element) => {
                  refs.current[index] = element;
                }}
                value={digit}
                maxLength={1}
                inputMode="numeric"
                onChange={(event) => updateDigit(index, event.target.value)}
              />
            ))}
          </div>
          <span className="mutedText">Expires in {Math.floor(seconds / 60)}:{String(seconds % 60).padStart(2, '0')}</span>
          <button className="primaryButton" type="button" onClick={verify} disabled={!otpUid || digits.join('').length !== 6}>
            {loading ? 'Verifying' : 'Verify OTP'}
          </button>
          <button className="ghostButton" type="button" onClick={sendOtp} disabled={!mobileNumber}>
            Resend OTP
          </button>
          {message && <div className="successBox">{message}</div>}
          {error && <div className="errorBox">{error}</div>}
        </div>
      </section>
    </main>
  );
}
