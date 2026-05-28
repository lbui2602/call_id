# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

-keepnames @dagger.hilt.android.lifecycle.HiltViewModel class * extends androidx.lifecycle.ViewModel
#Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
 <init>(...);
}

-keep, allowobfuscation, allowoptimization class org.kodein.type.TypeReference
-keep, allowobfuscation, allowoptimization class org.kodein.type.JVMAbstractTypeToken$Companion$WrappingTest

-keep, allowobfuscation, allowoptimization class * extends org.kodein.type.TypeReference
-keep, allowobfuscation, allowoptimization class * extends org.kodein.type.JVMAbstractTypeToken$Companion$WrappingTest

-keep class androidx.viewpager2.adapter.FragmentStateAdapter {*;}

# Please add these rules to your existing keep rules in order to suppress warnings.
# This is generated automatically by the Android Gradle plugin.
-dontwarn android.media.LoudnessCodecController$OnLoudnessCodecUpdateListener
-dontwarn android.media.LoudnessCodecController
-dontwarn com.facebook.infer.annotation.Nullsafe$Mode
-dontwarn com.facebook.infer.annotation.Nullsafe
-dontwarn com.google.android.gms.internal.stable.zza
-dontwarn com.google.android.gms.internal.stable.zzb


-keepattributes Signature

# For using GSON @Expose annotation
-keepattributes *Annotation*

# Gson specific classes
-dontwarn sun.misc.**

# Application classes that will be serialized/deserialized over Gson
-keep class com.google.gson.examples.android.model.** { <fields>; }


# Prevent proguard from stripping interface information from TypeAdapter, TypeAdapterFactory,
# JsonSerializer, JsonDeserializer instances (so they can be used in @JsonAdapter)
-keep class * extends com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

-keep class * implements java.io.Serializable {
    <fields>;
    <init>(...);
}
-keep class com.simplemobiletools.commons.models.PhoneNumber implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}
-keep class com.google.gson.** { *; }
-dontwarn com.google.gson.**

-keep class com.daimajia.easing.** { *; }
-keep class com.daimajia.androidanimations.** { *; }
#  Prevent R8 from leaving Data object members always null


# Retain generic signatures of TypeToken and its subclasses with R8 version 3.0 and higher.
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers,allowobfuscation class * {
  @com.google.gson.annotations.SerializedName <fields>;
  }
-keep class com.simplemobiletools.commons.models.PhoneNumber {
    <fields>;
    <init>(...);
}
-keep class com.simplemobiletools.commons.models.**{
 <fields>;
 <methods>;
 <init>(...);
}
-keep class com.callerid.call.blocker.security.models.**{*;}
-keep class com.callerid.call.blocker.security.ui.home.setings.myprofile.MyProfileActivity {
    <fields>;
    <methods>;
    <init>(...);
}-keep class com.callerid.call.blocker.security.ui.home.search.SearchNumberActivity {
    <fields>;
    <methods>;
    <init>(...);
}


  # Please add these rules to your existing keep rules in order to suppress warnings.
  # This is generated automatically by the Android Gradle plugin.
  -dontwarn com.google.android.gms.common.annotation.NoNullnessRewrite
  -dontwarn com.sun.org.apache.xml.internal.utils.PrefixResolver
  -dontwarn java.beans.BeanInfo
  -dontwarn java.beans.IndexedPropertyDescriptor
  -dontwarn java.beans.IntrospectionException
  -dontwarn java.beans.Introspector
  -dontwarn java.beans.MethodDescriptor
  -dontwarn java.beans.PropertyDescriptor
  -dontwarn java.rmi.Remote
  -dontwarn javax.servlet.ServletContext
  -dontwarn javax.servlet.http.HttpServlet
  -dontwarn javax.servlet.http.HttpServletRequest
  -dontwarn javax.servlet.http.HttpServletResponse
  -dontwarn javax.servlet.http.HttpSession
  -dontwarn org.jaxen.FunctionContext
  -dontwarn org.jaxen.NamespaceContext
  -dontwarn org.jaxen.Navigator
  -dontwarn org.jaxen.VariableContext
  -dontwarn org.jaxen.XPathFunctionContext
  -dontwarn org.jaxen.dom.DocumentNavigator
  -dontwarn org.python.core.Py
  -dontwarn org.python.core.PyDictionary
  -dontwarn org.python.core.PyException
  -dontwarn org.python.core.PyFloat
  -dontwarn org.python.core.PyInteger
  -dontwarn org.python.core.PyLong
  -dontwarn org.python.core.PyNone
  -dontwarn org.python.core.PyObject
  -dontwarn org.python.core.PySequence
  -dontwarn org.python.core.PyStringMap
  -dontwarn org.python.core.PySystemState
  -dontwarn org.zeroturnaround.javarebel.ClassEventListener
  -dontwarn org.zeroturnaround.javarebel.Reloader
  -dontwarn org.zeroturnaround.javarebel.ReloaderFactory
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**
-keep class com.callerid.call.blocker.security.models.Profile { *; }
-dontwarn com.yourpackage.Profile


-keep class com.callerid.call.blocker.security.networking.** { *; }

# Keep all classes in the package, including inner classes, fields, and methods
-keep class com.callerid.call.blocker.security.network.response.** { *; }

# Keep Gson @SerializedName annotations
-keepclassmembers,allowobfuscation class com.callerid.call.blocker.security.network.response.** {
    @com.google.gson.annotations.SerializedName <fields>;
}
# Đảm bảo giữ lại annotation @SerializedName
-keepclassmembers class com.callerid.call.blocker.security.network.response.** {
    @com.google.gson.annotations.SerializedName <fields>;
    static <fields>;
}

-keep class com.callerid.call.blocker.security.network.handle.Resource { *; }
-keep class com.callerid.call.blocker.security.network.handle.Resource$* { *; }
-keepclassmembers class com.callerid.call.blocker.security.network.handle.Resource {
    public static <methods>;
}
-keep class com.callerid.call.blocker.security.network.handle.ResponseHandler { *; }
-keep class com.callerid.call.blocker.security.network.response.Response { *; }
-keep class com.callerid.call.blocker.security.network.response.NumberInfoResponse { *; }
-keep class com.callerid.call.blocker.security.network.response.AppUserResults { *; }
-keep class com.callerid.call.blocker.security.network.response.Results { *; }
-keep class com.callerid.call.blocker.security.network.response.SuggestedName { *; }
-keep class com.callerid.call.blocker.security.models.SearchNumberInfoRequest { *; }



# Giữ lại tất cả subclasses của TypeToken (nếu dùng Gson)
-keep class com.google.gson.reflect.TypeToken
-keep class * extends com.google.gson.reflect.TypeToken { *; }

# Nếu bạn dùng Moshi hoặc các thư viện adapter tương tự
-keep class com.squareup.moshi.** { *; }
-dontwarn com.squareup.moshi.**

-keep interface com.callerid.call.blocker.security.network.ApiService
-keep class com.callerid.call.blocker.security.network.ApiService$* { *; }

-keep class com.callerid.call.blocker.security.network.response.** { *; }
-keepclassmembers class com.callerid.call.blocker.security.network.response.** {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class * {
    @com.google.gson.annotations.SerializedName <fields>;
}


-dontwarn com.fasterxml.jackson.annotation.JsonFormat
-dontwarn com.fasterxml.jackson.databind.JsonDeserializer
-dontwarn com.fasterxml.jackson.databind.module.SimpleModule
-dontwarn com.fasterxml.jackson.databind.ser.ContextualSerializer
-dontwarn com.fasterxml.jackson.databind.ser.std.StdSerializer
-dontwarn com.sun.org.apache.xpath.internal.XPath
-dontwarn com.sun.org.apache.xpath.internal.XPathContext
-dontwarn com.sun.org.apache.xpath.internal.objects.XBoolean
-dontwarn com.sun.org.apache.xpath.internal.objects.XNodeSet
-dontwarn com.sun.org.apache.xpath.internal.objects.XNull
-dontwarn com.sun.org.apache.xpath.internal.objects.XNumber
-dontwarn com.sun.org.apache.xpath.internal.objects.XObject
-dontwarn com.sun.org.apache.xpath.internal.objects.XString
-dontwarn java.rmi.RemoteException
-dontwarn java.rmi.UnexpectedException
-dontwarn java.rmi.server.RemoteObject
-dontwarn java.rmi.server.RemoteRef
-dontwarn java.rmi.server.RemoteStub
-dontwarn java.rmi.server.UnicastRemoteObject
-dontwarn java.rmi.server.Unreferenced
-dontwarn javax.el.ELContext
-dontwarn javax.el.ExpressionFactory
-dontwarn javax.el.VariableMapper
-dontwarn javax.servlet.GenericServlet
-dontwarn javax.servlet.RequestDispatcher
-dontwarn javax.servlet.ServletContextAttributeListener
-dontwarn javax.servlet.ServletContextListener
-dontwarn javax.servlet.ServletException
-dontwarn javax.servlet.ServletRequest
-dontwarn javax.servlet.ServletResponse
-dontwarn javax.servlet.http.HttpServletRequestWrapper
-dontwarn javax.servlet.http.HttpServletResponseWrapper
-dontwarn javax.servlet.http.HttpSessionAttributeListener
-dontwarn javax.servlet.http.HttpSessionListener
-dontwarn javax.servlet.jsp.JspApplicationContext
-dontwarn javax.servlet.jsp.JspContext
-dontwarn javax.servlet.jsp.JspEngineInfo
-dontwarn javax.servlet.jsp.JspException
-dontwarn javax.servlet.jsp.JspFactory
-dontwarn javax.servlet.jsp.JspWriter
-dontwarn javax.servlet.jsp.PageContext
-dontwarn javax.servlet.jsp.el.VariableResolver
-dontwarn javax.servlet.jsp.tagext.BodyContent
-dontwarn javax.servlet.jsp.tagext.BodyTag
-dontwarn javax.servlet.jsp.tagext.IterationTag
-dontwarn javax.servlet.jsp.tagext.JspFragment
-dontwarn javax.servlet.jsp.tagext.JspTag
-dontwarn javax.servlet.jsp.tagext.SimpleTag
-dontwarn javax.servlet.jsp.tagext.Tag
-dontwarn javax.servlet.jsp.tagext.TryCatchFinally
-dontwarn javax.swing.JTree
-dontwarn org.dom4j.Attribute
-dontwarn org.dom4j.Branch
-dontwarn org.dom4j.Document
-dontwarn org.dom4j.DocumentFactory
-dontwarn org.dom4j.DocumentType
-dontwarn org.dom4j.Element
-dontwarn org.dom4j.Node
-dontwarn org.dom4j.ProcessingInstruction
-dontwarn org.dom4j.QName
-dontwarn org.dom4j.tree.DefaultAttribute
-dontwarn org.jaxen.BaseXPath
-dontwarn org.jaxen.Context
-dontwarn org.jaxen.ContextSupport
-dontwarn org.jaxen.JaxenException
-dontwarn org.jaxen.dom.DOMXPath
-dontwarn org.jaxen.dom4j.Dom4jXPath
-dontwarn org.jaxen.jdom.JDOMXPath
-dontwarn org.jdom.Attribute
-dontwarn org.jdom.CDATA
-dontwarn org.jdom.Comment
-dontwarn org.jdom.DocType
-dontwarn org.jdom.Document
-dontwarn org.jdom.Element
-dontwarn org.jdom.EntityRef
-dontwarn org.jdom.Namespace
-dontwarn org.jdom.ProcessingInstruction
-dontwarn org.jdom.Text
-dontwarn org.jdom.output.XMLOutputter
-dontwarn org.mozilla.javascript.Context
-dontwarn org.mozilla.javascript.EvaluatorException
-dontwarn org.mozilla.javascript.Function
-dontwarn org.mozilla.javascript.NativeJavaObject
-dontwarn org.mozilla.javascript.Scriptable
-dontwarn org.mozilla.javascript.ScriptableObject
-dontwarn org.mozilla.javascript.Undefined
-dontwarn org.mozilla.javascript.UniqueTag
-dontwarn org.mozilla.javascript.Wrapper
-dontwarn org.python.core.PyClass
-dontwarn org.python.core.PyInstance
-dontwarn org.python.core.PyJavaInstance
-dontwarn org.python.core.PyString
-dontwarn org.python.core.PyType
-dontwarn org.python.util.PythonInterpreter
-dontwarn org.slf4j.Logger
-dontwarn org.slf4j.LoggerFactory
-dontwarn org.slf4j.Marker
-dontwarn org.slf4j.spi.LocationAwareLogger
-dontwarn org.w3c.dom.traversal.NodeIterator

 -keep,allowobfuscation,allowshrinking interface retrofit2.Call
 -keep,allowobfuscation,allowshrinking class retrofit2.Response

 -keep class com.google.android.gms.** { *; }
 -keep interface com.google.android.gms.** { *; }
 -keep class com.google.ads.** { *; }