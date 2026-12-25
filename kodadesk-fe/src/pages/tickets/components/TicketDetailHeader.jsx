import { Link } from "react-router";
import { ArrowLeft } from "lucide-react";
import { StatusBadge } from "@/components/shared/StatusBadge";
import { AppButton } from "@/components/shared/AppButton";

export function TicketDetailHeader({
  ticket,
  permissions,
  onCancel,
  onReopen,
  onConfirmResolution,
}) {
  return (
    <div className="flex flex-col gap-3">
      <Link
        to="/my-tickets"
        className="inline-flex w-fit items-center gap-1.5 text-sm font-medium text-primary hover:underline"
      >
        <ArrowLeft className="h-4 w-4" aria-hidden="true" />
        <span>My Tickets</span>
      </Link>

      <div className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div className="flex flex-col gap-2">
          <h1 className="text-page-heading text-text-primary">
            {ticket.id} / {ticket.title}
          </h1>

          <div className="flex flex-wrap items-center gap-2 text-xs text-text-secondary">
            <span>Ticket Status</span>
            <StatusBadge status={ticket.status} />
            <span className="ml-1">Approval Status</span>
            <StatusBadge status={ticket.approvalStatus} />
            <StatusBadge status={ticket.priority} />
          </div>
        </div>

        {/* Tombol aksi dinamis */}
        <div className="flex shrink-0 flex-wrap items-center gap-2.5">
          {permissions.canCancel && (
            <AppButton
              variant="danger"
              onClick={onCancel}
              className="bg-red-700 text-white hover:bg-red-800"
            >
              Cancel Ticket
            </AppButton>
          )}

          {permissions.canReviewResolution && (
            <>
              <AppButton variant="secondary" onClick={onReopen}>
                Reopen
              </AppButton>
              <AppButton variant="primary" onClick={onConfirmResolution}>
                Confirm Resolution
              </AppButton>
            </>
          )}
        </div>
      </div>
    </div>
  );
}
