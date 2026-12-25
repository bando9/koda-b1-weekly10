export function getTicketPermissions(ticket) {
  const { status, approvalStatus } = ticket;

  const isClosed = status === "CLOSED";
  //   const isCancelled = status === "CANCELLED";
  const isResolved = status === "RESOLVED";
  const isOpen = status === "OPEN";
  const isInProgress = status === "IN_PROGRESS";

  return {
    canCancel: isOpen,
    canReviewResolution: isResolved, // Reopen & Confirm Resolution
    canReply: isOpen || isInProgress || isResolved,
    showResolutionCard:
      (isResolved || isClosed) && Boolean(ticket.resolutionSummary),
    isApprovalBlocked: isOpen && approvalStatus === "AWAITING_APPROVAL",
  };
}

export function getTicketBanner(ticket) {
  const { id, status, approvalStatus } = ticket;

  if (status === "CLOSED") {
    return {
      variant: "success",
      message: "Resolution confirmed. This ticket is now closed.",
    };
  }

  if (status === "OPEN" && approvalStatus === "AWAITING_APPROVAL") {
    return {
      variant: "info",
      message: `Ticket ${id} is open. Work is blocked until supervisor approval.`,
    };
  }

  if (status === "OPEN" && approvalStatus === "NOT_REQUIRED") {
    return {
      variant: "info",
      message: `Ticket ${id} is open. IT Support will assign an agent.`,
    };
  }

  return null;
}

export function getApprovalMeta(ticket) {
  const { status, approvalStatus, approval } = ticket;

  if (status === "CANCELLED" && approvalStatus === "AWAITING_APPROVAL") {
    return "Ticket cancelled — approval no longer actionable.";
  }

  if (approvalStatus === "NOT_REQUIRED" && !approval?.decidedBy) {
    return "No approval required.";
  }

  if (approvalStatus === "AWAITING_APPROVAL") {
    return `Requested by ${approval?.requestedBy || ticket.requester} · ${approval?.requestedAt || ticket.createdAt}`;
  }

  if (approvalStatus === "REJECTED") {
    const base = `${approval?.decidedBy || "Supervisor"} · ${approval?.decidedAt || ticket.updatedAt}`;
    return approval?.reason ? `${base} · ${approval.reason}` : base;
  }

  if (approval?.decidedBy) {
    return `Decided by ${approval.decidedBy} · ${approval.decidedAt || ticket.updatedAt}`;
  }

  return null;
}

export function getCancelModalCopy(ticket) {
  if (ticket.approvalStatus === "AWAITING_APPROVAL") {
    return {
      title: `Cancel ${ticket.category || "Request"}`,
      description: `Cancel ${ticket.id}? Its approval will no longer be actionable.`,
    };
  }

  if (ticket.category === "Asset Request") {
    return {
      title: "Cancel Laptop Request",
      description: `Cancel ${ticket.id}? This ticket cannot be worked on after it is cancelled.`,
    };
  }

  return {
    title: "Cancel Ticket",
    description: `Cancel ${ticket.id}? This ticket can’t be worked on after it’s cancelled.`,
  };
}

export function getTicketActionModalConfig(actionType, ticket) {
  if (actionType === "cancel") {
    const copy = getCancelModalCopy(ticket);
    return {
      ...copy,
      cancelLabel: "Back",
      confirmLabel: "Cancel Ticket",
      confirmVariant: "danger",
    };
  }

  if (actionType === "reopen") {
    return {
      title: "Reopen Ticket",
      description: `Reopen ${ticket.id} if the issue still isn’t working. This returns it to In Progress.`,
      cancelLabel: "Back",
      confirmLabel: "Reopen Ticket",
      confirmVariant: "primary",
    };
  }

  if (actionType === "confirm") {
    return {
      title: "Confirm Resolution",
      description: `Confirm that the resolution is working. ${ticket.id} will be closed.`,
      cancelLabel: "Back",
      confirmLabel: "Confirm Resolution",
      confirmVariant: "primary",
    };
  }

  return null;
}
