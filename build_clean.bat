@echo off
echo =========================================
echo Cleaning and Building Titans Client...
echo =========================================

"C:\Program Files\Java\jdk-21\bin\java.exe" -cp gradle\wrapper\gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain clean build

echo.
echo =========================================
echo Build finished! 
echo You can find the new .jar file in:
echo build\libs\
echo =========================================
pause
