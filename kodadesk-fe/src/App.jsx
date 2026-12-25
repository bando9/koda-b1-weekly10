import { Route, Routes } from "react-router";
import Example from "./pages/Example";
import { AuthLayout } from "./layouts/AuthLayout";
import { LoginPage } from "./pages/auth/LoginPage";
import { RegisterPage } from "./pages/auth/RegisterPage";
import { RoleGuard } from "./components/common/RoleGuard";
import { AppLayout } from "./layouts/AppLayout";
import { RequesterDashboardPage } from "./pages/dashboard/RequesterDashboardPage";
import { CreateTicketPage } from "./pages/tickets/RequesterCreateTicketPage";
import { MyTicketsPage } from "./pages/tickets/RequesterMyTicketPage";

function App() {
  return (
    <Routes>
      <Route path="/example" element={<Example />} />

      <Route element={<AuthLayout />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
      </Route>

      <Route element={<RoleGuard />}>
        <Route element={<AppLayout unreadCount={2} />}>
          <Route element={<RoleGuard allowedRoles={["REQUESTER"]} />}>
            <Route path="/dashboard" element={<RequesterDashboardPage />} />
            <Route path="/tickets/new" element={<CreateTicketPage />} />
            <Route path="/my-tickets" element={<MyTicketsPage />} />
          </Route>
        </Route>
      </Route>
    </Routes>
  );
}

export default App;
