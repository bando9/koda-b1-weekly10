import { cn } from "@/lib/utils";

const COMMENT_VARIANTS = {
  public: {
    container: "bg-white border-[#E2E8F0]",
    header: "text-[#244FC7]",
    defaultLabel: "Public reply",
  },
  internal: {
    container: "bg-[#FEF3C7] border-amber-200/80",
    header: "text-[#92400E]",
    defaultLabel: "Internal note — visible to authorized staff",
  },
};

export function TicketCommentItem({
  variant = "public", // "public" | "internal"
  label,
  author,
  message,
  className,
  ...props
}) {
  const styles = COMMENT_VARIANTS[variant] || COMMENT_VARIANTS.public;

  return (
    <div
      className={cn(
        "flex flex-col gap-1.5 rounded-xl border p-4 text-sm",
        styles.container,
        className,
      )}
      {...props}
    >
      <p className={cn("text-xs font-semibold", styles.header)}>
        {label || styles.defaultLabel}
      </p>
      {author && <p className="text-xs font-medium text-[#64748B]">{author}</p>}
      <p className="pt-0.5 text-sm leading-relaxed text-[#192B4C]">{message}</p>
    </div>
  );
}
