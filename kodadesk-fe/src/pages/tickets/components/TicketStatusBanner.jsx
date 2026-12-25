import { StatusBanner } from "@/components/shared/StatusBanner";

export function TicketStatusBanner({ banner }) {
  if (!banner) return null;

  return (
    <StatusBanner variant={banner.variant} className="flex w-full">
      {banner.message}
    </StatusBanner>
  );
}
