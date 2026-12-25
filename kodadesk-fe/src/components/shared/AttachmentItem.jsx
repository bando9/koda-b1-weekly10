import {
  AlertCircle,
  CheckCircle2,
  Download,
  FileText,
  Loader2,
  RotateCcw,
  X,
} from "lucide-react";
import { cn } from "@/lib/utils";

const STATUS_STYLES = {
  ready: {
    container: "bg-white border-[#E2E8F0]",
    subtitle: "text-[#64748B]",
    icon: FileText,
    iconColor: "text-[#64748B]",
  },
  uploading: {
    container: "bg-white border-[#E2E8F0]",
    subtitle: "text-[#244FC7]",
    icon: Loader2,
    iconColor: "text-[#244FC7] animate-spin",
  },
  uploaded: {
    container: "bg-white border-[#E2E8F0]",
    subtitle: "text-[#166534]",
    icon: CheckCircle2,
    iconColor: "text-[#166534]",
  },
  error: {
    container: "bg-[#FEE2E2] border-red-200",
    subtitle: "text-[#B91C1C]",
    icon: AlertCircle,
    iconColor: "text-[#B91C1C]",
  },
  failed: {
    container: "bg-[#FEE2E2] border-red-200",
    subtitle: "text-[#B91C1C]",
    icon: AlertCircle,
    iconColor: "text-[#B91C1C]",
  },
};

export function AttachmentItem({
  fileName,
  fileSize,
  status = "ready", // "ready" | "uploading" | "uploaded" | "error" | "failed"
  errorMessage = "File exceeds 5 MB",
  showIcon = true,
  onDownload,
  onRetry,
  onRemove,
  className,
  ...props
}) {
  const config = STATUS_STYLES[status] || STATUS_STYLES.ready;
  const StatusIcon = config.icon;

  const renderSubtitle = () => {
    switch (status) {
      case "uploading":
        return "Uploading...";

      case "uploaded":
        return (
          <span className="inline-flex items-center gap-1">
            {fileSize && <span>{fileSize} ·</span>}
            {onDownload ? (
              <button
                type="button"
                onClick={onDownload}
                className="inline-flex items-center gap-1 font-medium hover:underline cursor-pointer"
              >
                Download
              </button>
            ) : (
              <span>Download</span>
            )}
          </span>
        );

      case "error":
        return errorMessage;

      case "failed":
        return (
          <span className="inline-flex items-center gap-1">
            <span>Upload failed ·</span>
            {onRetry ? (
              <button
                type="button"
                onClick={onRetry}
                className="inline-flex items-center gap-1 font-medium hover:underline cursor-pointer"
              >
                Retry
              </button>
            ) : (
              <span>Retry</span>
            )}
          </span>
        );

      case "ready":
      default:
        return fileSize ? `${fileSize} · Ready to upload` : "Ready to upload";
    }
  };

  return (
    <div
      className={cn(
        "flex items-center justify-between gap-3 rounded-xl border px-4 py-3 text-sm transition-colors",
        config.container,
        className,
      )}
      {...props}
    >
      <div className="flex min-w-0 items-center gap-3">
        {showIcon && (
          <StatusIcon
            className={cn("h-4 w-4 shrink-0", config.iconColor)}
            aria-hidden="true"
          />
        )}
        <div className="flex min-w-0 flex-col gap-0.5">
          <p className="truncate font-semibold text-[#192B4C]" title={fileName}>
            {fileName}
          </p>
          <p className={cn("text-xs font-medium", config.subtitle)}>
            {renderSubtitle()}
          </p>
        </div>
      </div>

      {/* Action button kanan opsional */}
      <div className="flex shrink-0 items-center gap-1">
        {status === "uploaded" && onDownload && (
          <button
            type="button"
            onClick={onDownload}
            aria-label={`Download ${fileName}`}
            className="rounded-md p-1.5 text-[#166534] hover:bg-green-50 cursor-pointer"
          >
            <Download className="h-4 w-4" />
          </button>
        )}

        {status === "failed" && onRetry && (
          <button
            type="button"
            onClick={onRetry}
            aria-label={`Retry upload ${fileName}`}
            className="rounded-md p-1.5 text-[#B91C1C] hover:bg-red-200/60 cursor-pointer"
          >
            <RotateCcw className="h-4 w-4" />
          </button>
        )}

        {onRemove && status !== "uploading" && (
          <button
            type="button"
            onClick={onRemove}
            aria-label={`Remove ${fileName}`}
            className="rounded-md p-1.5 text-[#64748B] hover:bg-slate-200/60 hover:text-[#192B4C] cursor-pointer"
          >
            <X className="h-4 w-4" />
          </button>
        )}
      </div>
    </div>
  );
}
