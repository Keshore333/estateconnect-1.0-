import { User } from './user.model';
import { Property } from './property.model';

export interface Feedback {
  feedbackId?: number;
  feedbackText: string;
  date: string;
  category: string;

  sentiment?: string;
  sentimentScore?: number;
  aiTags?: string;

  user?: { userId: number } | User;
  property?: { propertyId: number } | Property;

  User?: { userId: number } | User;
  Property?: { propertyId: number } | Property;
}