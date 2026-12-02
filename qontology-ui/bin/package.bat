@echo off
REM This file is part of qOntology.
REM
REM Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.
REM
REM Use, reproduction, modification, and distribution of this file are
REM subject to the terms of the LICENSE file in the project root directory.
REM
REM For both commercial and non-commercial use, you must comply with the
REM requirements in LICENSE to retain the qOntology logo, copyright notices,
REM license notices, and attribution information. Any removal, concealment,
REM obscuring, replacement, or modification of such marks or notices requires
REM a separate commercial license obtained in advance from
REM Jiangsu Qiantong Technology Co., Ltd.
REM
REM When reproducing, modifying, or distributing this file or derivative
REM source code, you must retain this file header notice in its entirety.
REM
REM This notice is a summary of the license terms. The LICENSE file governs
REM the specific rights and obligations.
REM
REM Commercial licensing inquiries: https://docs.qontology.cn/business/policy.html

echo.
echo [��Ϣ] ��װWeb���̣�����node_modules�ļ���
echo.

%~d0
cd %~dp0

cd ..
yarn --registry=https://registry.npmmirror.com

pause
