package com.koda.kodadesk.ticket.atachments.models;

import org.springframework.core.io.Resource;

public record AttachmentDownload(
                TicketAttachment metadata,
                Resource resource) {

}
