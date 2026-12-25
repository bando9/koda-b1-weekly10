import { Ticket } from "lucide-react";
import { Card } from "@/components/ui/card";
import { cn } from "@/lib/utils";

const ICON_TONES = {
  blue: "bg-[#EEF2FF] text-[#244FC7]",
  amber: "bg-[#FEF3C7] text-[#244FC7]",
  green: "bg-[#DCFCE7] text-[#166534]",
  red: "bg-[#FEE2E2] text-[#B91C1C]",
};

export function StatCard({
  value,
  label,
  icon: Icon = Ticket,
  tone = "blue", // "blue" | "amber" | "green" | "red"
  className,
  ...props
}) {
  return (
    <Card
      className={cn(
        "flex flex-col gap-3 rounded-xl border border-[#E2E8F0] bg-white p-5 shadow-none",
        className,
      )}
      {...props}
    >
      <div
        className={cn(
          "flex h-9 w-9 items-center justify-center rounded-lg",
          ICON_TONES[tone] || ICON_TONES.blue,
        )}
      >
        <Icon className="h-5 w-5" aria-hidden="true" />
      </div>

      <div className="flex flex-col gap-0.5">
        <p className="text-3xl font-semibold tracking-tight text-[#192B4C]">
          {value}
        </p>
        <p className="text-xs font-medium text-[#64748B]">{label}</p>
      </div>
    </Card>
  );
}
