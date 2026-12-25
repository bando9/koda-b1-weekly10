import { Link, useNavigate } from "react-router";
import {
  ArrowRight,
  ChevronLeft,
  ChevronRight,
  ClipboardCheck,
  Inbox,
  PlayCircle,
  Plus,
  Ticket,
} from "lucide-react";
import { Card } from "@/components/ui/card";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { useAuth } from "@/contexts/AuthContext";
import { AppButton } from "@/components/shared/AppButton";
import { StatCard } from "@/components/shared/StatCard";
import { StatusBadge } from "@/components/shared/StatusBadge";

// Mock data sementara sesuai tampilan req-dashboard.png
// Nanti tinggal diganti dengan hasil fetch API GET /api/tickets/me?page=1&size=4
const MOCK_STATS = {
  total: "04",
  open: "03",
  inProgress: "00",
  awaitingApproval: "01",
};

const MOCK_RECENT_TICKETS = [
  {
    id: "KD-0501",
    title: "Laptop tidak menyala",
    category: "Hardware Repair",
    priority: "HIGH",
    status: "OPEN",
    approvalStatus: "NOT_REQUIRED",
    assignee: "Unassigned",
    updatedAt: "09:00",
  },
  {
    id: "KD-0502",
    title: "Permintaan akses VPN",
    category: "Access Request",
    priority: "MEDIUM",
    status: "RESOLVED",
    approvalStatus: "APPROVED",
    assignee: "Bayu",
    updatedAt: "10:00",
  },
  {
    id: "KD-0503",
    title: "Permintaan laptop baru",
    category: "Asset Request",
    priority: "MEDIUM",
    status: "OPEN",
    approvalStatus: "REJECTED",
    assignee: "Unassigned",
    updatedAt: "09:20",
  },
  {
    id: "KD-0504",
    title: "Permintaan akses ERP",
    category: "Access Request",
    priority: "MEDIUM",
    status: "OPEN",
    approvalStatus: "AWAITING_APPROVAL",
    assignee: "Unassigned",
    updatedAt: "09:30",
  },
];

export function RequesterDashboardPage() {
  const { user } = useAuth();
  const navigate = useNavigate();

  const displayName = user?.fullName || user?.name || user?.username || "Rani";

  // Cari tiket terbaru yang butuh review resolusi (status RESOLVED)
  const resolvedTicket = MOCK_RECENT_TICKETS.find(
    (ticket) => ticket.status === "RESOLVED",
  );

  return (
    <div className="flex flex-col gap-6">
      {/* Header Page */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div className="flex flex-col gap-1">
          <h1 className="text-page-heading text-text-primary">
            Good morning, {displayName}.
          </h1>
          <p className="text-body text-text-secondary">
            Track your requests and see what needs your attention.
          </p>
        </div>
        <AppButton
          variant="primary"
          onClick={() => navigate("/tickets/new")}
          className="w-full sm:w-auto"
        >
          <Plus className="h-4 w-4" aria-hidden="true" />
          <span>Create Ticket</span>
        </AppButton>
      </div>

      {/* Stat Cards (4 kolom di desktop, 2 kolom di tablet) */}
      <section className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard
          value={MOCK_STATS.total}
          label="Total My Tickets"
          icon={Ticket}
          tone="blue"
        />
        <StatCard
          value={MOCK_STATS.open}
          label="Open"
          icon={Inbox}
          tone="blue"
        />
        <StatCard
          value={MOCK_STATS.inProgress}
          label="In Progress"
          icon={PlayCircle}
          tone="blue"
        />
        <StatCard
          value={MOCK_STATS.awaitingApproval}
          label="Awaiting Approval"
          icon={ClipboardCheck}
          tone="amber"
        />
      </section>

      {/* Recent My Tickets Table Card */}
      <Card className="overflow-hidden rounded-surface border border-border bg-surface shadow-none">
        {/* Card Header */}
        <div className="flex items-center justify-between gap-4 px-6 py-5">
          <div className="flex flex-col gap-0.5">
            <h2 className="text-section-heading text-text-primary">
              Recent My Tickets
            </h2>
            <p className="text-body text-text-secondary">
              Updates on tickets you submitted.
            </p>
          </div>

          <Link
            to="/my-tickets"
            className="shrink-0 text-sm font-semibold text-primary hover:underline"
          >
            View all
          </Link>
        </div>

        {/* Table (overflow-x-auto agar aman di layar tablet/mobile) */}
        <div className="overflow-x-auto">
          <Table>
            <TableHeader>
              <TableRow className="border-y border-border bg-background/60 hover:bg-background/60">
                <TableHead className="px-6 text-xs font-medium text-text-secondary">
                  Ticket
                </TableHead>
                <TableHead className="text-xs font-medium text-text-secondary">
                  Title
                </TableHead>
                <TableHead className="text-xs font-medium text-text-secondary">
                  Category
                </TableHead>
                <TableHead className="text-xs font-medium text-text-secondary">
                  Priority
                </TableHead>
                <TableHead className="text-xs font-medium text-text-secondary">
                  Ticket Status
                </TableHead>
                <TableHead className="text-xs font-medium text-text-secondary">
                  Approval Status
                </TableHead>
                <TableHead className="text-xs font-medium text-text-secondary">
                  Assignee
                </TableHead>
                <TableHead className="px-6 text-right text-xs font-medium text-text-secondary">
                  Updated (WIB)
                </TableHead>
              </TableRow>
            </TableHeader>

            <TableBody>
              {MOCK_RECENT_TICKETS.map((ticket) => (
                <TableRow
                  key={ticket.id}
                  className="border-b border-border transition-colors hover:bg-background/40"
                >
                  <TableCell className="px-6 py-4">
                    <Link
                      to={`/tickets/${ticket.id}`}
                      className="font-semibold text-primary hover:underline"
                    >
                      {ticket.id}
                    </Link>
                  </TableCell>
                  <TableCell className="py-4 font-medium text-text-primary">
                    {ticket.title}
                  </TableCell>
                  <TableCell className="py-4 text-text-secondary">
                    {ticket.category}
                  </TableCell>
                  <TableCell className="py-4">
                    <StatusBadge status={ticket.priority} />
                  </TableCell>
                  <TableCell className="py-4">
                    <StatusBadge status={ticket.status} />
                  </TableCell>
                  <TableCell className="py-4">
                    <StatusBadge status={ticket.approvalStatus} />
                  </TableCell>
                  <TableCell className="py-4 text-text-secondary">
                    {ticket.assignee}
                  </TableCell>
                  <TableCell className="px-6 py-4 text-right text-text-secondary">
                    {ticket.updatedAt}
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </div>

        {/* Table Footer / Pagination */}
        <div className="flex flex-col items-center justify-between gap-3 px-6 py-4 text-xs text-text-secondary sm:flex-row">
          <span>Showing 1–{MOCK_RECENT_TICKETS.length} of 4 · 22 Dec 2026</span>

          <div className="flex items-center gap-1">
            <button
              type="button"
              disabled
              aria-label="Previous page"
              className="flex h-7 w-7 items-center justify-center rounded-md text-text-secondary disabled:opacity-40"
            >
              <ChevronLeft className="h-4 w-4" />
            </button>
            <span className="flex h-7 w-7 items-center justify-center rounded-md bg-primary-soft font-semibold text-primary">
              1
            </span>
            <button
              type="button"
              disabled
              aria-label="Next page"
              className="flex h-7 w-7 items-center justify-center rounded-md text-text-secondary disabled:opacity-40"
            >
              <ChevronRight className="h-4 w-4" />
            </button>
          </div>
        </div>
      </Card>

      {/* Bottom Action Cards (2 kolom) */}
      <section className="grid gap-4 md:grid-cols-2">
        {/* Card 1: Resolution to review */}
        <Card className="flex flex-col gap-2 rounded-surface border border-border bg-surface p-6 shadow-none">
          <h3 className="text-base font-semibold text-text-primary">
            Resolution to review
          </h3>
          <p className="text-body text-text-secondary">
            {resolvedTicket
              ? `${resolvedTicket.assignee} resolved ${resolvedTicket.id}. Confirm or reopen the request after checking VPN access.`
              : "No resolved tickets waiting for your confirmation right now."}
          </p>
          {resolvedTicket && (
            <div className="pt-1">
              <Link
                to={`/tickets/${resolvedTicket.id}`}
                className="inline-flex items-center gap-1.5 text-sm font-semibold text-primary hover:underline"
              >
                <span>Review {resolvedTicket.id}</span>
                <ArrowRight className="h-4 w-4" aria-hidden="true" />
              </Link>
            </div>
          )}
        </Card>

        {/* Card 2: Need a hand? */}
        <Card className="flex flex-col gap-2 rounded-surface border border-border bg-surface p-6 shadow-none">
          <h3 className="text-base font-semibold text-text-primary">
            Need a hand?
          </h3>
          <p className="text-body text-text-secondary">
            Start a request for hardware, access or other internal support.
          </p>
          <div className="pt-1">
            <Link
              to="/tickets/new"
              className="inline-flex items-center gap-1.5 text-sm font-semibold text-primary hover:underline"
            >
              <span>Create a ticket</span>
              <ArrowRight className="h-4 w-4" aria-hidden="true" />
            </Link>
          </div>
        </Card>
      </section>
    </div>
  );
}
