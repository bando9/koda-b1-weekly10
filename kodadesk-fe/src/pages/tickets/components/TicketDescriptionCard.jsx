import { Card } from "@/components/ui/card";
import { AttachmentItem } from "@/components/shared/AttachmentItem";

export function TicketDescriptionCard({ description, attachments = [] }) {
  return (
    <Card className="flex flex-col gap-4 rounded-surface border border-border bg-surface p-6 shadow-none">
      <h2 className="text-section-heading text-text-primary">Description</h2>
      <p className="text-body leading-relaxed text-text-primary">
        {description}
      </p>

      {attachments.length > 0 && (
        <div className="flex flex-col gap-2">
          {attachments.map((file) => (
            <AttachmentItem
              key={file.id || file.name}
              fileName={file.name}
              fileSize={file.size}
              onDownload={() => console.log("Download:", file.name)}
            />
          ))}
        </div>
      )}
    </Card>
  );
}
