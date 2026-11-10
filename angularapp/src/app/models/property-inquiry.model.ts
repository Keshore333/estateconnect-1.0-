import { User } from './user.model';
import { Property } from './property.model';

/**
 * An inquiry as sent to and received from /api/inquiries.
 *
 * When sending, user and property only need their ids; when receiving they
 * are the full objects. Status, dates and the admin response are optional
 * because the backend or the admin fills them in.
 */
export interface PropertyInquiry {
  inquiryId?: number;
  user?: { userId: number } | User | any;
  User?: { userId: number } | User | any;
  property?: { propertyId: number } | Property | any;
  Property?: { propertyId: number } | Property | any;
  message: string;
  status?: string;
  inquiryDate?: string;
  responseDate?: string;
  adminResponse?: string;
  priority: string;
  contactDetails?: string;
}
