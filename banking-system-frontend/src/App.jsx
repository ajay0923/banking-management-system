import { Navigate, Outlet, Route, Routes } from 'react-router-dom';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import { useAuth } from './context/AuthContext.jsx';
import AppShell from './layouts/AppShell.jsx';
import Login from './pages/auth/Login.jsx';
import OtpVerification from './pages/auth/OtpVerification.jsx';
import Register from './pages/auth/Register.jsx';
import AdminDashboard from './pages/admin/AdminDashboard.jsx';
import BranchManagement from './pages/admin/BranchManagement.jsx';
import PeopleModule from './pages/admin/PeopleModule.jsx';
import About from './pages/common/About.jsx';
import Contact from './pages/common/Contact.jsx';
import Profile from './pages/common/Profile.jsx';
import AuditLogs from './pages/manager/AuditLogs.jsx';
import ManagerDashboard from './pages/manager/ManagerDashboard.jsx';
import ManagerAccounts from './pages/manager/ManagerAccounts.jsx';
import ManagerTickets from './pages/manager/ManagerTickets.jsx';
import Reports from './pages/manager/Reports.jsx';
import StaffManagement from './pages/manager/StaffManagement.jsx';
import SystemOverview from './pages/manager/SystemOverview.jsx';
import AllAccounts from './pages/staff/AllAccounts.jsx';
import DepositMoney from './pages/staff/DepositMoney.jsx';
import SearchAccount from './pages/staff/SearchAccount.jsx';
import StaffDashboard from './pages/staff/StaffDashboard.jsx';
import StaffTransactions from './pages/staff/StaffTransactions.jsx';
import StaffUsers from './pages/staff/StaffUsers.jsx';
import Tickets from './pages/staff/Tickets.jsx';
import Cards from './pages/user/Cards.jsx';
import ComplaintsEnquiries from './pages/user/ComplaintsEnquiries.jsx';
import MyAccount from './pages/user/MyAccount.jsx';
import MyTransactions from './pages/user/MyTransactions.jsx';
import Statements from './pages/user/Statements.jsx';
import TransferMoney from './pages/user/TransferMoney.jsx';
import UserDashboard from './pages/user/UserDashboard.jsx';

function DashboardRedirect() {
  const { homePath } = useAuth();
  return <Navigate to={homePath} replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/otp" element={<OtpVerification />} />
      <Route element={<AppShell />}>
        <Route element={<ProtectedRoute roles={['USER']} />}>
          <Route path="/user" element={<UserDashboard />} />
          <Route path="/user/account" element={<MyAccount />} />
          <Route path="/user/transfer" element={<TransferMoney />} />
          <Route path="/user/transactions" element={<MyTransactions />} />
          <Route path="/user/cards" element={<Cards />} />
          <Route path="/user/enquiries" element={<ComplaintsEnquiries />} />
          <Route path="/user/statements" element={<Statements />} />
        </Route>
        <Route element={<ProtectedRoute roles={['STAFF', 'MANAGER', 'ADMIN']} />}>
          <Route path="/staff" element={<StaffDashboard />} />
          <Route path="/staff/search-account" element={<SearchAccount />} />
          <Route path="/staff/deposit" element={<DepositMoney />} />
          <Route path="/staff/accounts" element={<AllAccounts />} />
          <Route path="/staff/transactions" element={<StaffTransactions />} />
          <Route path="/staff/tickets" element={<Tickets />} />
          <Route path="/staff/users" element={<StaffUsers />} />
        </Route>
        <Route element={<ProtectedRoute roles={['MANAGER', 'ADMIN']} />}>
          <Route path="/manager" element={<ManagerDashboard />} />
          <Route path="/manager/overview" element={<SystemOverview />} />
          <Route path="/manager/staff" element={<StaffManagement />} />
          <Route path="/manager/accounts" element={<ManagerAccounts />} />
          <Route path="/manager/tickets" element={<ManagerTickets />} />
          <Route path="/manager/reports" element={<Reports />} />
          <Route path="/manager/audit-logs" element={<AuditLogs />} />
        </Route>
        <Route element={<ProtectedRoute roles={['ADMIN']} />}>
          <Route path="/admin" element={<AdminDashboard />} />
          <Route path="/admin/branches" element={<BranchManagement />} />
          <Route path="/admin/managers" element={<PeopleModule role="MANAGER" title="Managers" />} />
          <Route path="/admin/staff" element={<PeopleModule role="STAFF" title="Staff" />} />
          <Route path="/admin/users" element={<PeopleModule role="USER" title="Users" />} />
          <Route path="/admin/audit-logs" element={<AuditLogs />} />
        </Route>
        <Route path="/about" element={<About />} />
        <Route path="/contact" element={<Contact />} />
        <Route path="/profile" element={<Profile />} />
        <Route path="/" element={<DashboardRedirect />} />
        <Route path="*" element={<DashboardRedirect />} />
      </Route>
    </Routes>
  );
}
