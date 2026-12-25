import { X } from "lucide-react";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogTitle,
} from "@/components/ui/dialog";
import { AppButton } from "@/components/shared/AppButton";
import { cn } from "@/lib/utils";

export function ConfirmActionModal({
  open,
  onOpenChange,
  title,
  description,
  cancelLabel = "Back",
  confirmLabel = "Confirm",
  confirmVariant = "primary", // "primary" | "danger"
  isLoading = false,
  onConfirm,
}) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent
        showCloseButton={false}
        className="w-full max-w-115 gap-0 rounded-surface border border-border bg-surface p-6 shadow-lg"
      >
        {/* Header: Judul + Tombol Close (X) biru */}
        <div className="flex items-start justify-between gap-4">
          <DialogTitle className="text-section-heading font-semibold text-text-primary">
            {title}
          </DialogTitle>

          <button
            type="button"
            onClick={() => onOpenChange(false)}
            aria-label="Close dialog"
            className="flex h-7 w-7 shrink-0 items-center justify-center rounded-md text-primary transition-colors hover:bg-primary-soft"
          >
            <X className="h-4 w-4" aria-hidden="true" />
          </button>
        </div>

        {/* Deskripsi */}
        <DialogDescription className="mt-2.5 text-body leading-relaxed text-text-secondary">
          {description}
        </DialogDescription>

        {/* Footer Buttons */}
        <div className="mt-6 flex items-center justify-end gap-2.5">
          <AppButton
            type="button"
            variant="secondary"
            disabled={isLoading}
            onClick={() => onOpenChange(false)}
          >
            {cancelLabel}
          </AppButton>

          <AppButton
            type="button"
            variant={confirmVariant === "danger" ? "danger" : "primary"}
            isLoading={isLoading}
            onClick={onConfirm}
            className={cn(
              confirmVariant === "danger" &&
                "bg-red-700 text-white hover:bg-red-800",
            )}
          >
            {confirmLabel}
          </AppButton>
        </div>
      </DialogContent>
    </Dialog>
  );
}
