package com.faircloud.shared.core.application.command.handler;

import com.faircloud.shared.core.application.ApplicationService;
import com.faircloud.shared.core.application.command.Command;

/**
 * 命令处理接口
 *
 * @param <C> 命令
 * @author Felix Cheng
 */
public interface CommandHandler<C extends Command, R> extends ApplicationService {

    /**
     * 处理命令
     *
     * @param cmd 命令
     */
    R handle(C cmd);
}