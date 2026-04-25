export const ActivityStatus = {
  DRAFT: 'DRAFT',
  PUBLISHED: 'PUBLISHED',
  ONGOING: 'ONGOING',
  COMPLETED: 'COMPLETED',
  CANCELLED: 'CANCELLED'
}

export const ActivityStatusMap = {
  [ActivityStatus.DRAFT]: { label: '草稿', type: 'info' },
  [ActivityStatus.PUBLISHED]: { label: '已发布', type: 'success' },
  [ActivityStatus.ONGOING]: { label: '进行中', type: 'warning' },
  [ActivityStatus.COMPLETED]: { label: '已完成', type: '' },
  [ActivityStatus.CANCELLED]: { label: '已取消', type: 'danger' }
}

export const RegistrationStatus = {
  PENDING: 'PENDING',
  APPROVED: 'APPROVED',
  REJECTED: 'REJECTED',
  CANCELLED: 'CANCELLED'
}

export const RegistrationStatusMap = {
  [RegistrationStatus.PENDING]: { label: '待审核', type: 'warning' },
  [RegistrationStatus.APPROVED]: { label: '已通过', type: 'success' },
  [RegistrationStatus.REJECTED]: { label: '已拒绝', type: 'danger' },
  [RegistrationStatus.CANCELLED]: { label: '已取消', type: 'info' }
}

export const CertificateStatus = {
  NOT_GENERATED: 'NOT_GENERATED',
  GENERATED: 'GENERATED',
  SENT: 'SENT'
}

export const CertificateStatusMap = {
  [CertificateStatus.NOT_GENERATED]: { label: '未生成', type: 'info' },
  [CertificateStatus.GENERATED]: { label: '已生成', type: 'success' },
  [CertificateStatus.SENT]: { label: '已发送', type: 'success' }
}

export const UserRole = {
  STUDENT: 'STUDENT',
  ORGANIZER: 'ORGANIZER',
  ADMIN: 'ADMIN'
}

export const UserRoleMap = {
  [UserRole.STUDENT]: { label: '学生', type: '' },
  [UserRole.ORGANIZER]: { label: '组织者', type: 'primary' },
  [UserRole.ADMIN]: { label: '管理员', type: 'danger' }
}

export const NotificationType = {
  REGISTRATION_APPROVED: 'REGISTRATION_APPROVED',
  REGISTRATION_REJECTED: 'REGISTRATION_REJECTED',
  ACTIVITY_STARTED: 'ACTIVITY_STARTED',
  ACTIVITY_COMPLETED: 'ACTIVITY_COMPLETED',
  CERTIFICATE_READY: 'CERTIFICATE_READY',
  POINTS_AWARDED: 'POINTS_AWARDED',
  SYSTEM_MESSAGE: 'SYSTEM_MESSAGE'
}

export const NotificationTypeMap = {
  [NotificationType.REGISTRATION_APPROVED]: { label: '报名通过', color: '#67C23A' },
  [NotificationType.REGISTRATION_REJECTED]: { label: '报名拒绝', color: '#F56C6C' },
  [NotificationType.ACTIVITY_STARTED]: { label: '活动开始', color: '#409EFF' },
  [NotificationType.ACTIVITY_COMPLETED]: { label: '活动完成', color: '#909399' },
  [NotificationType.CERTIFICATE_READY]: { label: '证书就绪', color: '#E6A23C' },
  [NotificationType.POINTS_AWARDED]: { label: '积分到账', color: '#67C23A' },
  [NotificationType.SYSTEM_MESSAGE]: { label: '系统消息', color: '#909399' }
}
