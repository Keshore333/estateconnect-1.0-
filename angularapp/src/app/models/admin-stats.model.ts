/** Numbers for the Admin Control Panel cards, from GET /api/admin/stats. */
export interface AdminStats {
  totalProperties: number;
  totalInquiries: number;
  totalFeedbacks: number;
  /** Inquiries that are neither Resolved nor Closed. */
  unresolvedInquiries: number;
  highPriorityInquiries: number;
}
