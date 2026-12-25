import { useState } from "react";

import { Ticket } from "lucide-react";
import { StatusBadge } from "@/components/shared/StatusBadge";
import { Button } from "@base-ui/react";
import { AppButton } from "@/components/shared/AppButton";
import { StatusBanner } from "@/components/shared/StatusBanner";
import { FormField } from "@/components/shared/FormField";
import { AttachmentItem } from "@/components/shared/AttachmentItem";
import { TicketStateCard } from "@/components/shared/TicketStateCard";
import { NotificationItem } from "@/components/shared/NotificationItem";
import { TicketCommentItem } from "@/components/shared/TicketCommentItem";
import { StatCard } from "@/components/shared/StatCard";

const CATEGORIES = [
  { value: "hardware", label: "Hardware" },
  { value: "software", label: "Software" },
  { value: "network", label: "Network / VPN" },
];

function Example() {
  const [category, setCategory] = useState("");
  return (
    <div className="space-y-5 my-5 mx-1">
      <h1 className="text-center font-bold text-2xl">Test</h1>
      <Button className="text-white">clic me</Button>
      <div className="flex flex-wrap gap-2">
        {/* Langsung dari enum backend (otomatis label & warna) */}
        <StatusBadge status="OPEN" />
        <StatusBadge status="IN_PROGRESS" />
        <StatusBadge status="ON_HOLD" />
        <StatusBadge status="RESOLVED" />
        <StatusBadge status="CLOSED" />
        <StatusBadge status="CANCELLED" />

        {/* Approval */}
        <StatusBadge status="AWAITING_APPROVAL" />
        <StatusBadge status="APPROVED" />
        <StatusBadge status="REJECTED" />
        <StatusBadge status="NOT_REQUIRED" />

        {/* Priority */}
        <StatusBadge status="HIGH" />
        <StatusBadge status="MEDIUM" />
        <StatusBadge status="LOW" />

        {/* General */}
        <StatusBadge status="ACTIVE" />
        <StatusBadge status="INACTIVE" />
        <StatusBadge status="STATUS" />

        {/* Custom override tanpa harus nambah ke STATUS_CONFIG */}
        <StatusBadge label="Urgent" tone="red" />
        <StatusBadge status="OPEN" showDot={false} />
      </div>
      <div>
        <AppButton variant="primary">Continue</AppButton>
        <AppButton variant="primary" disabled>
          Continue
        </AppButton>

        <AppButton variant="secondary">Continue</AppButton>

        <AppButton variant="ghost">Continue</AppButton>

        <AppButton variant="destructive">Continue</AppButton>

        <AppButton variant="primary" isLoading>
          Saving...
        </AppButton>
      </div>
      <div>
        <StatusBanner variant="info">Changes saved.</StatusBanner>
        <StatusBanner variant="success">Changes saved.</StatusBanner>
        <StatusBanner variant="warning">Changes saved.</StatusBanner>
        <StatusBanner variant="error">Changes saved.</StatusBanner>
      </div>
      <div className="flex space-x-4">
        <FormField
          label="Category"
          type="select"
          placeholder="Select a category"
          value={category}
          onValueChange={setCategory}
          options={CATEGORIES}
        />

        {/* Error */}
        <FormField
          label="Category"
          type="select"
          placeholder="Select a category"
          options={CATEGORIES}
          error="This field is required."
        />

        {/* Disabled */}
        <FormField
          label="Category"
          type="select"
          placeholder="Select a category"
          options={CATEGORIES}
          disabled
        />

        {/* Read-only (contoh Input teks) */}
        <FormField label="Ticket Title" value="VPN access request" readOnly />
      </div>
      <div className="flex space-x-3">
        {/* Versi persis seperti gambar (tanpa ikon) */}
        <AttachmentItem
          fileName="vpn-request.pdf"
          fileSize="240 KB"
          status="ready"
          showIcon={false}
        />

        {/* Versi dengan ikon Lucide & action */}
        <AttachmentItem fileName="vpn-request.pdf" status="uploading" />
        <AttachmentItem
          fileName="vpn-request.pdf"
          fileSize="240 KB"
          status="uploaded"
          onDownload={() => console.log("Download")}
        />
        <AttachmentItem
          fileName="vpn-request.pdf"
          status="error"
          errorMessage="File exceeds 5 MB"
          onRemove={() => console.log("Remove")}
        />
        <AttachmentItem
          fileName="vpn-request.pdf"
          status="failed"
          onRetry={() => console.log("Retry")}
          onRemove={() => console.log("Remove")}
        />
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
        {/* 1. Data / Populated */}
        <TicketStateCard
          state="data"
          title="KD-0502 / Permintaan akses VPN"
          description="Access Request · Medium · Bayu"
        />

        {/* 2. Loading Skeleton */}
        <TicketStateCard state="loading" />

        {/* 3. Empty State */}
        <TicketStateCard
          state="empty"
          onAction={() => console.log("Navigate to create ticket")}
        />

        {/* 4. No Matching Results */}
        <TicketStateCard
          state="no-results"
          onAction={() => console.log("Reset filters")}
        />

        {/* 5. Error State */}
        <TicketStateCard
          state="error"
          onAction={() => console.log("Refetch API")}
        />
      </div>

      <div className="grid gap-3 sm:grid-cols-2">
        <NotificationItem
          title="Ticket resolved"
          message="KD-0502 has been resolved."
          timestamp="22 Dec 2026, 10:00 WIB"
          isRead={false}
          onClick={() => console.log("Mark as read")}
        />
        <NotificationItem
          title="Ticket resolved"
          message="KD-0502 has been resolved."
          timestamp="22 Dec 2026, 10:00 WIB"
          isRead={true}
        />
      </div>

      <div className="grid gap-3 sm:grid-cols-2">
        <TicketCommentItem
          variant="public"
          author="Bayu"
          message="Akses VPN telah dikonfigurasi. Silakan lakukan pengecekan kembali."
        />
        <TicketCommentItem
          variant="internal"
          author="Bayu"
          message="Permission VPN telah diverifikasi sesuai policy internal."
        />
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard value="04" label="Total tickets" icon={Ticket} tone="blue" />
        <StatCard value="04" label="Total tickets" icon={Ticket} tone="amber" />
      </div>
    </div>
  );
}

export default Example;
