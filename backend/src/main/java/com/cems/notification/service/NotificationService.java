package com.cems.notification.service;

import com.cems.notification.vo.*;
import com.cems.common.result.PageResult;
import com.cems.common.validation.PageQuery;
public interface NotificationService {
    PageResult<NotificationVO> list(PageQuery page,Boolean unread);
    ReadVO read(long id);
}
