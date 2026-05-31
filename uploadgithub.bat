@echo off
title Mythos GitHub Tool

echo ================================
echo     Mythos GitHub Tool
echo ================================
echo.
echo Pilih mode:
echo 1. Upload pertama (init repo)
echo 2. Update project
echo.

set /p mode=Masukkan pilihan (1/2): 

echo.
set /p username=Masukkan username GitHub (default: labsaurus): 
if "%username%"=="" set username=labsaurus

if "%mode%"=="1" goto first_upload
if "%mode%"=="2" goto update_only

echo Pilihan tidak valid!
pause
exit

:: ================================
:first_upload
echo === MODE: Upload Pertama ===

set /p repo=Masukkan nama repository: 
set /p msg=Pesan commit (default: initial commit): 
if "%msg%"=="" set msg=initial commit

:: Init git kalau belum ada
if not exist ".git" (
    echo Inisialisasi git...
    git init
)

echo Menambahkan file...
git add .

echo Commit...
git commit -m "%msg%"

git branch -M main

echo Setting remote...
git remote remove origin 2>nul
git remote add origin https://github.com/%username%/%repo%.git

echo Upload ke GitHub...
git push -u origin main

echo ================================
echo SELESAI!
echo Repo: https://github.com/%username%/%repo%
echo ================================
pause
exit

:: ================================
:update_only
echo === MODE: Update ===

if not exist ".git" (
    echo ERROR: Folder ini belum di-init git!
    pause
    exit
)

set /p msg=Pesan commit (default: update): 
if "%msg%"=="" set msg=update

echo Menambahkan perubahan...
git add .

echo Commit...
git commit -m "%msg%"

echo Push ke GitHub...
git push

echo ================================
echo UPDATE SELESAI!
echo ================================
pause
exit