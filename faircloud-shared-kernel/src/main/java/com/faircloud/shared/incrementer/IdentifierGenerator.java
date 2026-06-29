package com.faircloud.shared.incrementer;

/**
 * Id Generator
 *
 * @author Felix Cheng
 */
public interface IdentifierGenerator {

    /**
     * 获取下一个ID
     * @return id
     */
    long nextId();
}
