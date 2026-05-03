import { useAuth } from '../../context/AuthContext.jsx';

export default function Profile() {
  const { user } = useAuth();

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Profile</h1>
          <p>Your current authenticated session.</p>
        </div>
      </div>
      <section className="panel profileGrid">
        <div>
          <span>Name</span>
          <strong>{user?.name || user?.username}</strong>
        </div>
        <div>
          <span>Username</span>
          <strong>{user?.username}</strong>
        </div>
        <div>
          <span>Role</span>
          <strong>{user?.role}</strong>
        </div>
        <div>
          <span>Branch</span>
          <strong>{user?.branchId || '-'}</strong>
        </div>
      </section>
    </div>
  );
}
