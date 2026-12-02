<!--
This file is part of qOntology.

Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.

Use, reproduction, modification, and distribution of this file are
subject to the terms of the LICENSE file in the project root directory.

For both commercial and non-commercial use, you must comply with the
requirements in LICENSE to retain the qOntology logo, copyright notices,
license notices, and attribution information. Any removal, concealment,
obscuring, replacement, or modification of such marks or notices requires
a separate commercial license obtained in advance from
Jiangsu Qiantong Technology Co., Ltd.

When reproducing, modifying, or distributing this file or derivative
source code, you must retain this file header notice in its entirety.

This notice is a summary of the license terms. The LICENSE file governs
the specific rights and obligations.

Commercial licensing inquiries: https://docs.qontology.cn/business/policy.html
-->

<template>
    <div class="line-dialog">
        <el-timeline>
            <el-timeline-item
                v-for="(item, index) in lineData"
                :key="index"
                :icon="item.icon"
                :type="'primary'"
                :color="item.color"
                :size="item.size || 'large'"
                :hollow="true"
            >
                <div :class="['line-card']">
                    <div class="line-title">
                        <span class="title-text" :title="item.name">{{ item.name }}</span>
                        <dict-tag :options="app_event_type" :value="item.type" />
                        <el-tag class="title-toggle" @click="item.toggle = !item.toggle">
                            <span class="toggle-text">{{ item.toggle ? '收起' : '展开' }}</span>
                            <el-icon :class="{ toggle: item.toggle }"><ArrowRight /></el-icon>
                        </el-tag>
                    </div>
                    <div class="line-content">
                        <div class="line-item">
                            <div class="line-label">发生时间:</div>
                            <div class="line-value">{{ item.timestamp }}</div>
                        </div>
                        <div class="line-item">
                            <div class="line-label">发生地点:</div>
                            <div class="line-value">{{ item.occurPlace }}</div>
                        </div>
                        <el-collapse-transition>
                            <div v-if="item.toggle">
                                <div class="line-item">
                                    <div class="line-label">参与实体:</div>
                                    <div class="line-value entity-tags">
                                        <el-tag
                                            v-for="tag in item.entityList"
                                            :key="tag"
                                            @click="handleEntityClick(tag)"
                                            >{{ tag.entityName }}</el-tag>
                                    </div>
                                </div>
                                <div class="line-item">
                                    <div class="line-label">事件描述:</div>
                                    <div class="line-value">{{ item.description }}</div>
                                </div>

                                <div class="line-item line-item-c">
                                    <div class="line-label">操作:</div>
                                    <div class="line-value">
                                        <el-checkbox
                                            v-model="item.checked"
                                            :label="item"
                                            @change="handleCheckboxChange(item)"
                                            :key="item.id"
                                        >
                                            查看图谱
                                        </el-checkbox>
                                    </div>
                                </div>
                            </div>
                        </el-collapse-transition>
                    </div>
                </div>
            </el-timeline-item>
        </el-timeline>
    </div>
</template>
<script setup name="LineDialog">
    import moment from 'moment';

    const { proxy } = getCurrentInstance();
    const { app_event_type } = proxy.useDict('app_event_type');
    const props = defineProps({
        data: {
            type: Array,
            default: () => []
        }
    });
    const emit = defineEmits(['handleEntityClick', 'handleEventClick']);
    const lineStore = reactive({
        lineData: []
    });
    const { lineData } = toRefs(lineStore);
    watch(
        () => props.data,
        (val) => {
            lineData.value = val.map((item) => {
                return {
                    ...item,
                    timestamp: moment(item.occurTime).format('YYYY-MM-DD'),
                    toggle: false,
                    checked: false
                };
            });
        },
        {
            immediate: true
        }
    );
    const handleEntityClick = (tag) => {
        emit('handleEntityClick', tag);
    };
    // 1. 新增：维护选中的项（替换为你的实际循环数据，这里假设是list数组）
    // 注意：如果这是循环中的子组件，需把selectedItems定义在父组件并通过props传递

    // 使用计算属性获取所有选中的项
    const selectedItems = computed(() => {
        return lineData.value.filter((item) => item.checked);
    });
    // 2. 新增：计算合并后的entityList（核心）
    const mergedEntityList = computed(() => {
        // 如果没有选中的项，返回所有项的实体
        if (selectedItems.value.length === 0) {
            // const allEntities = [];
            // lineData.value.forEach(item => {
            //   if (item.entityList && Array.isArray(item.entityList)) {
            //     allEntities.push(...item.entityList);
            //   }
            // });
            // const uniqueEntities = Array.from(
            //     new Map(
            //         allEntities.map(item => [item.entityName || item.id, item])
            //     ).values()
            // );
            // return uniqueEntities;
            return null;
        }

        // 如果有选中的项，只返回选中项的实体
        const allEntities = [];
        selectedItems.value.forEach((item) => {
            if (item.entityList && Array.isArray(item.entityList)) {
                allEntities.push(...item.entityList);
            }
        });
        const uniqueEntities = Array.from(
            new Map(allEntities.map((item) => [item.entityId || item.id, item])).values()
        );
        return uniqueEntities;
    });

    const handleCheckboxChange = () => {
        // 每次勾选/取消，都传递合并后的所有数据
        emit('handleEventClick', mergedEntityList.value);
    };

</script>
<style lang="scss" scoped>
    .line-dialog {
        height: 100%;
        width: 345px;
        padding: var(--qt-space-5) var(--qt-space-3) var(--qt-space-5) var(--qt-space-5);
        background-color: var(--qt-surface-background);
        margin-right: var(--qt-space-3);
        overflow-y: auto;
        &::-webkit-scrollbar {
            width: 0px;
        }
        :deep(.el-timeline) {
            padding: 0;
            .el-timeline-item {
                padding-bottom: 0px;
            }
            .el-timeline-item__tail {
                border-left-width: 1px;
                left: 6px;
                background: var(--qt-border-color);
            }
            .el-timeline-item__wrapper {
                padding-left: 24px;
            }
            .el-timeline-item__node--large {
                width: 18px;
                height: 18px;
            }
            .el-timeline-item__node.is-hollow {
                border-width: 4px;
            }
        }
        :deep(.line-card) {
            min-height: 24px;
            overflow: hidden;
            font-family: var(--qt-font-family);
            .el-tag.el-tag--default .el-tag__content {
                font-size: var(--qt-font-size-small) !important;
            }
            .line-title {
                display: flex;
                align-items: center;
                font-size: var(--qt-font-size-base);
                position: relative;
                .title-text {
                    cursor: pointer;
                    font-weight: 600;
                    font-size: var(--qt-font-size-base);
                    color: var(--qt-text-primary);
                    max-width: 100px;
                    overflow: hidden;
                    text-overflow: ellipsis;
                    white-space: nowrap;
                    margin-right: 10px;
                }
                .title-toggle {
                    cursor: pointer;
                    user-select: none;
                    position: absolute;
                    right: 0;
                    transform: rotate(0deg);
                    border: 1px solid var(--qt-element-fixed-primary) !important;
                    .el-tag__content {
                        display: flex;
                        align-items: center;
                    }
                    .toggle-text {
                        display: inline-block;
                        font-size: var(--qt-font-size-small) !important;
                        line-height: 1;
                        margin-right: 3px;
                    }
                    .el-icon {
                        font-weight: bold;
                        font-size: var(--qt-font-size-small);
                        transition: transform 0.3s ease-in-out;
                    }
                    .toggle {
                        transform: rotate(90deg);
                    }
                }
            }
            .line-content {
                padding: 10px 0;
                .line-item {
                    display: flex;
                    line-height: 22px;
                    margin-bottom: 10px;
                    font-weight: 400;
                    .line-label {
                        width: 60px;
                        text-align: right;
                        margin-right: 6px;
                        color: var(--qt-text-primary);
                    }
                    .line-value {
                        width: calc(100% - 66px);
                        word-break: break-all;
                        color: var(--qt-text-regular);
                        text-align: justify;
                    }
                }
                .line-item-c {
                    align-items: center;
                }
            }
            .entity-tags {
                display: flex;
                flex-wrap: wrap;
                gap: 0.5rem;
                .el-tag {
                    cursor: pointer;
                    background: var(--qt-divider-color);
                    color: var(--qt-text-secondary);
                }
            }
        }
    }
</style>
