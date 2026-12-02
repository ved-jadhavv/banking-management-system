import { Navigate, Route, Routes } from "react-router-dom";
import ProtectedRoute from "./components/ProtectedRoute";
import AppLayout from "./components/AppLayout";
import Login from "./pages/Login";
import Register from "./pages/Register";
import CustomerDashboard from "./pages/CustomerDashboard";
import Accounts from "./pages/Accounts";
import MoneyTransfer from "./pages/MoneyTransfer";
import TransactionHistory from "./pages/TransactionHistory";
import TransactionDetails from "./pages/TransactionDetails";
import Profile from "./pages/Profile";
import AdminDashboard from "./pages/AdminDashboard";
import AdminCustomers from "./pages/AdminCustomers";
import AdminAccounts from "./pages/AdminAccounts";
import AdminTransactions from "./pages/AdminTransactions";
import { useAuth } from "./context/AuthContext";

function HomeRedirect() {
  const { user, isAuthenticated } = useAuth();
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  return <Navigate to={user?.role === "ADMIN" ? "/admin" : "/customer"} replace />;
}

export default function App() {
  return <Routes>
    <Route path="/" element={<HomeRedirect />} />
    <Route path="/login" element={<Login />} />
    <Route path="/register" element={<Register />} />
    <Route element={<ProtectedRoute roles={["CUSTOMER"]} />}>
      <Route element={<AppLayout />}>
        <Route path="/customer" element={<CustomerDashboard />} />
        <Route path="/customer/accounts" element={<Accounts />} />
        <Route path="/customer/transfer" element={<MoneyTransfer />} />
        <Route path="/customer/transactions" element={<TransactionHistory />} />
        <Route path="/customer/transactions/:referenceNumber" element={<TransactionDetails />} />
        <Route path="/customer/profile" element={<Profile />} />
      </Route>
    </Route>
    <Route element={<ProtectedRoute roles={["ADMIN"]} />}>
      <Route element={<AppLayout admin />}>
        <Route path="/admin" element={<AdminDashboard />} />
        <Route path="/admin/customers" element={<AdminCustomers />} />
        <Route path="/admin/accounts" element={<AdminAccounts />} />
        <Route path="/admin/transactions" element={<AdminTransactions />} />
      </Route>
    </Route>
    <Route path="*" element={<HomeRedirect />} />
  </Routes>;
}
