import { useMemo, useState } from "react";
import { Link, useNavigate } from "react-router";
import {
  ChevronDown,
  ChevronLeft,
  ChevronRight,
  ListFilter,
  Plus,
  Search,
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
import { AppButton } from "@/components/shared/AppButton";
import { StatusBadge } from "@/components/shared/StatusBadge";
import { TicketStateCard } from "@/components/shared/TicketStateCard";
import { cn } from "@/lib/utils";

const STATUS_TABS = [
  { label: "All", value: "ALL" },
  { label: "Open", value: "OPEN" },
  { label: "In Progress", value: "IN_PROGRESS" },
  { label: "On Hold", value: "ON_HOLD" },
  { label: "Resolved", value: "RESOLVED" },
  { label: "Closed", value: "CLOSED" },
  { label: "Cancelled", value: "CANCELLED" },
];

const APPROVAL_OPTIONS = [
  { label: "Approval status", value: "ALL" },
  { label: "Not Required", value: "NOT_REQUIRED" },
  { label: "Awaiting Approval", value: "AWAITING_APPROVAL" },
  { label: "Approved", value: "APPROVED" },
  { label: "Rejected", value: "REJECTED" },
];

const PRIORITY_OPTIONS = [
  { label: "Priority", value: "ALL" },
  { label: "High", value: "HIGH" },
  { label: "Medium", value: "MEDIUM" },
  { label: "Low", value: "LOW" },
];

// Mock data sementara sesuai tampilan requester-my-tikets.png
// Nanti tinggal diganti hasil fetch GET /api/tickets/me dengan query params filter
const MOCK_TICKETS = [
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

export function MyTicketsPage() {
  const navigate = useNavigate();

  const [activeStatus, setActiveStatus] = useState("ALL");
  const [searchQuery, setSearchQuery] = useState("");
  const [approvalFilter, setApprovalFilter] = useState("ALL");
  const [priorityFilter, setPriorityFilter] = useState("ALL");

  const hasActiveFilters =
    activeStatus !== "ALL" ||
    searchQuery.trim() !== "" ||
    approvalFilter !== "ALL" ||
    priorityFilter !== "ALL";

  const filteredTickets = useMemo(() => {
    const query = searchQuery.trim().toLowerCase();

    return MOCK_TICKETS.filter((ticket) => {
      if (activeStatus !== "ALL" && ticket.status !== activeStatus) {
        return false;
      }
      if (
        approvalFilter !== "ALL" &&
        ticket.approvalStatus !== approvalFilter
      ) {
        return false;
      }
      if (priorityFilter !== "ALL" && ticket.priority !== priorityFilter) {
        return false;
      }
      if (
        query &&
        !ticket.id.toLowerCase().includes(query) &&
        !ticket.title.toLowerCase().includes(query)
      ) {
        return false;
      }
      return true;
    });
  }, [activeStatus, searchQuery, approvalFilter, priorityFilter]);

  const handleClearFilters = () => {
    setActiveStatus("ALL");
    setSearchQuery("");
    setApprovalFilter("ALL");
    setPriorityFilter("ALL");
  };

  return (
    <div className="flex flex-col gap-6">
      {/* Page Header */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div className="flex flex-col gap-1">
          <h1 className="text-page-heading text-text-primary">My Tickets</h1>
          <p className="text-body text-text-secondary">
            Find and track requests you’ve submitted.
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

      {/* Filter Card */}
      <Card className="flex flex-col gap-4 rounded-surface border border-border bg-surface p-4 shadow-none">
        {/* Status Tabs */}
        <div className="flex items-center gap-1 overflow-x-auto pb-1 sm:pb-0">
          {STATUS_TABS.map((tab) => {
            const isActive = activeStatus === tab.value;
            return (
              <button
                key={tab.value}
                type="button"
                onClick={() => setActiveStatus(tab.value)}
                className={cn(
                  "shrink-0 rounded-md px-3 py-1.5 text-sm font-medium transition-colors",
                  isActive
                    ? "bg-primary-soft text-primary"
                    : "text-text-secondary hover:bg-background hover:text-text-primary",
                )}
              >
                {tab.label}
              </button>
            );
          })}
        </div>

        {/* Search & Filter Controls */}
        <div className="flex flex-col gap-3 lg:flex-row lg:items-center">
          {/* Search Input */}
          <div className="relative min-w-0 flex-1">
            <Search
              className="pointer-events-none absolute top-1/2 left-3.5 h-4 w-4 -translate-y-1/2 text-text-secondary"
              aria-hidden="true"
            />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search by ticket number or title"
              className="h-10 w-full rounded-control border border-border bg-surface pr-3.5 pl-10 text-sm text-text-primary outline-none transition-colors placeholder:text-text-secondary focus:border-primary"
            />
          </div>

          <div className="flex flex-wrap items-center gap-2.5">
            {/* Approval Status Dropdown */}
            <div className="relative">
              <select
                aria-label="Filter by approval status"
                value={approvalFilter}
                onChange={(e) => setApprovalFilter(e.target.value)}
                className="h-10 appearance-none rounded-control border border-border bg-surface pr-8 pl-3.5 text-sm font-medium text-text-primary outline-none transition-colors hover:bg-background focus:border-primary"
              >
                {APPROVAL_OPTIONS.map((opt) => (
                  <option key={opt.value} value={opt.value}>
                    {opt.label}
                  </option>
                ))}
              </select>
              <ChevronDown
                className="pointer-events-none absolute top-1/2 right-2.5 h-4 w-4 -translate-y-1/2 text-text-secondary"
                aria-hidden="true"
              />
            </div>

            {/* Priority Dropdown */}
            <div className="relative">
              <select
                aria-label="Filter by priority"
                value={priorityFilter}
                onChange={(e) => setPriorityFilter(e.target.value)}
                className="h-10 appearance-none rounded-control border border-border bg-surface pr-8 pl-3.5 text-sm font-medium text-text-primary outline-none transition-colors hover:bg-background focus:border-primary"
              >
                {PRIORITY_OPTIONS.map((opt) => (
                  <option key={opt.value} value={opt.value}>
                    {opt.label}
                  </option>
                ))}
              </select>
              <ChevronDown
                className="pointer-events-none absolute top-1/2 right-2.5 h-4 w-4 -translate-y-1/2 text-text-secondary"
                aria-hidden="true"
              />
            </div>

            {/* Filters / Reset Button */}
            <AppButton
              type="button"
              variant="secondary"
              size="sm"
              onClick={handleClearFilters}
              className="h-10 px-3.5"
              title={hasActiveFilters ? "Clear active filters" : "Filters"}
            >
              <ListFilter className="h-4 w-4" aria-hidden="true" />
              <span>{hasActiveFilters ? "Clear" : "Filters"}</span>
            </AppButton>
          </div>
        </div>
      </Card>

      {/* Tickets Table Card */}
      <Card className="overflow-hidden rounded-surface border border-border bg-surface shadow-none">
        <div className="flex flex-col gap-0.5 px-6 py-5">
          <h2 className="text-section-heading text-text-primary">
            All your tickets
          </h2>
          <p className="text-body text-text-secondary">
            Updates on tickets you submitted.
          </p>
        </div>

        {filteredTickets.length === 0 ? (
          <div className="px-6 pb-6">
            <TicketStateCard
              state={hasActiveFilters ? "no-results" : "empty"}
              onAction={
                hasActiveFilters
                  ? handleClearFilters
                  : () => navigate("/tickets/new")
              }
            />
          </div>
        ) : (
          <>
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
                  {filteredTickets.map((ticket) => (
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
              <span>
                Showing 1–{filteredTickets.length} of {filteredTickets.length} ·
                22 Dec 2026
              </span>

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
          </>
        )}
      </Card>
    </div>
  );
}
