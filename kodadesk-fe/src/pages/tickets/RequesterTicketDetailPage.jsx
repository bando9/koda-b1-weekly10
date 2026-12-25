import { useState } from "react";
import { useParams } from "react-router";
import {
  getTicketActionModalConfig,
  getTicketBanner,
  getTicketPermissions,
} from "./ticketRules";
import { TicketDetailHeader } from "./components/TicketDetailHeader";
import { TicketStatusBanner } from "./components/TicketStatusBanner";
import { TicketDescriptionCard } from "./components/TicketDescriptionCard";
import { TicketConversationCard } from "./components/TicketConversationCard";
import { TicketActivityCard } from "./components/TicketActivityCard";
import { TicketInfoCard } from "./components/TicketInfoCard";
import { TicketApprovalCard } from "./components/TicketApprovalCard";
import { TicketResolutionCard } from "./components/TicketResolutionCard";
import { ConfirmActionModal } from "@/components/shared/ConfirmActionModal";

// Mock data sementara sesuai screenshot (nanti diganti GET /api/tickets/:id)
const MOCK_TICKETS_MAP = {
  "KD-0501": {
    id: "KD-0501",
    title: "Laptop tidak menyala",
    status: "OPEN",
    approvalStatus: "NOT_REQUIRED",
    priority: "HIGH",
    requester: "Rani",
    category: "Hardware Repair",
    ticketType: "Incident",
    supportTeam: "IT Support",
    assignee: "Unassigned",
    createdAt: "22 Dec 2026, 09:00 WIB",
    updatedAt: "22 Dec 2026, 09:15 WIB",
    description: "Laptop tidak menyala saat tombol daya ditekan.",
    attachments: [],
    comments: [],
    activities: [{ label: "Created · Rani", time: "09:00 WIB" }],
  },
  "KD-0502": {
    id: "KD-0502",
    title: "Permintaan akses VPN",
    status: "RESOLVED",
    approvalStatus: "APPROVED",
    priority: "MEDIUM",
    requester: "Rani",
    category: "Access Request",
    ticketType: "Service Request",
    supportTeam: "IT Support",
    assignee: "Bayu",
    createdAt: "22 Dec 2026, 09:00 WIB",
    updatedAt: "22 Dec 2026, 10:00 WIB",
    description:
      "Saya membutuhkan akses VPN agar dapat terhubung ke jaringan perusahaan saat bekerja dari rumah.",
    attachments: [{ id: 1, name: "vpn-request.pdf", size: "240 KB" }],
    comments: [
      {
        id: 1,
        author: "Bayu",
        role: "Agent",
        createdAt: "22 Dec 2026, 09:58 WIB",
        message:
          "Akses VPN telah dikonfigurasi. Silakan lakukan pengecekan kembali.",
        isInternal: false,
      },
    ],
    approval: { decidedBy: "Dimas", decidedAt: "22 Dec 2026, 09:10 WIB" },
    resolutionSummary:
      "Akses VPN berhasil dikonfigurasi dan koneksi telah diuji.",
    activities: [
      { label: "Created · Rani", time: "09:00 WIB" },
      { label: "Approval Approved · Dimas", time: "09:10 WIB" },
      { label: "Agent Assigned · Dimas", time: "09:15 WIB" },
      { label: "Resolved · Bayu", time: "10:00 WIB" },
    ],
  },
  "KD-0503": {
    id: "KD-0503",
    title: "Permintaan laptop baru",
    status: "CANCELLED",
    approvalStatus: "REJECTED",
    priority: "MEDIUM",
    requester: "Rani",
    category: "Asset Request",
    ticketType: "Service Request",
    supportTeam: "IT Support",
    assignee: "Unassigned",
    createdAt: "22 Dec 2026, 09:00 WIB",
    updatedAt: "22 Dec 2026, 09:15 WIB",
    description:
      "Saya mengajukan laptop pengganti untuk pekerjaan sehari-hari.",
    attachments: [],
    comments: [],
    approval: {
      decidedBy: "Dimas",
      decidedAt: "22 Dec 2026, 09:20 WIB",
      reason: "Laptop existing masih layak digunakan.",
    },
    activities: [
      { label: "Created · Rani", time: "09:00 WIB" },
      { label: "Approval Rejected · Dimas", time: "09:10 WIB" },
    ],
  },
  "KD-0504": {
    id: "KD-0504",
    title: "Permintaan akses ERP",
    status: "OPEN",
    approvalStatus: "AWAITING_APPROVAL",
    priority: "MEDIUM",
    requester: "Rani",
    category: "Access Request",
    ticketType: "Service Request",
    supportTeam: "IT Support",
    assignee: "Unassigned",
    createdAt: "22 Dec 2026, 09:00 WIB",
    updatedAt: "22 Dec 2026, 09:15 WIB",
    description: "Saya membutuhkan akses ERP untuk pekerjaan operasional.",
    attachments: [{ id: 2, name: "erp-access.pdf", size: "148 KB" }],
    comments: [],
    approval: { requestedBy: "Rani", requestedAt: "22 Dec 2026, 09:30 WIB" },
    activities: [{ label: "Created · Rani", time: "09:00 WIB" }],
  },
};

export function TicketDetailPage() {
  const { id } = useParams();
  const initialTicket = MOCK_TICKETS_MAP[id] || MOCK_TICKETS_MAP["KD-0502"];
  const [ticket, setTicket] = useState(initialTicket);
  const [activeModal, setActiveModal] = useState(null);

  const permissions = getTicketPermissions(ticket);
  const banner = getTicketBanner(ticket);
  const modalConfig = activeModal
    ? getTicketActionModalConfig(activeModal, ticket)
    : null;

  const handleConfirmModalAction = () => {
    if (activeModal === "cancel") {
      setTicket((prev) => ({ ...prev, status: "CANCELLED" }));
    } else if (activeModal === "reopen") {
      setTicket((prev) => ({ ...prev, status: "IN_PROGRESS" }));
    } else if (activeModal === "confirm") {
      setTicket((prev) => ({ ...prev, status: "CLOSED" }));
    }
    setActiveModal(null);
  };

  const handleConfirmResolution = () => {
    setTicket((prev) => ({
      ...prev,
      status: "CLOSED",
    }));
  };

  const handleSendReply = (message) => {
    setTicket((prev) => ({
      ...prev,
      comments: [
        ...prev.comments,
        {
          id: Date.now(),
          author: prev.requester,
          role: "Requester",
          createdAt: "Just now",
          message,
          isInternal: false,
        },
      ],
    }));
  };

  return (
    <div className="flex flex-col gap-6">
      <TicketDetailHeader
        ticket={ticket}
        permissions={permissions}
        onCancel={() => setActiveModal("cancel")}
        onReopen={() => setActiveModal("reopen")}
        onConfirmResolution={handleConfirmResolution}
      />

      <TicketStatusBanner banner={banner} />

      <div className="grid items-start gap-6 lg:grid-cols-[1fr_320px]">
        {/* Kolom Kiri */}
        <div className="flex flex-col gap-6">
          <TicketDescriptionCard
            description={ticket.description}
            attachments={ticket.attachments}
          />
          <TicketConversationCard
            comments={ticket.comments}
            canReply={permissions.canReply}
            onSendReply={handleSendReply}
          />
          <TicketActivityCard activities={ticket.activities} />
        </div>

        {/* Kolom Kanan */}
        <div className="flex flex-col gap-6">
          <TicketInfoCard ticket={ticket} />
          <TicketApprovalCard ticket={ticket} />
          {permissions.showResolutionCard && (
            <TicketResolutionCard summary={ticket.resolutionSummary} />
          )}
        </div>
      </div>

      {modalConfig && (
        <ConfirmActionModal
          open={Boolean(activeModal)}
          onOpenChange={(open) => {
            if (!open) setActiveModal(null);
          }}
          title={modalConfig.title}
          description={modalConfig.description}
          cancelLabel={modalConfig.cancelLabel}
          confirmLabel={modalConfig.confirmLabel}
          confirmVariant={modalConfig.confirmVariant}
          onConfirm={handleConfirmModalAction}
        />
      )}
    </div>
  );
}
