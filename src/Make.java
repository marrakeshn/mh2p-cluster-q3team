import jdk.internal.org.objectweb.asm.*;
import static jdk.internal.org.objectweb.asm.Opcodes.*;
import java.nio.file.*;
class Make {
 public static void main(String[] args)throws Exception{
  for(String f:args){
   var cr=new ClassReader(Files.readAllBytes(Path.of(f)));
   var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);
   String name=cr.getClassName(),sig="(Ljava/lang/String;)V";
   cr.accept(new ClassVisitor(ASM8,w){
    boolean found;
    public void visit(int version,int access,String n,String s,String p,String[] i){
     super.visit(V1_4,access,n,s,p,i);
    }
    public MethodVisitor visitMethod(int a,String n,String d,String s,String[] e){
     if(n.equals("sendMirrorCommand") && d.equals(sig)){
      found=true; n="mapSendReady";a=ACC_FINAL;
     }
     return super.visitMethod(a,n,d,s,e);
    }
    public void visitEnd(){
     if(name.endsWith("CarPlayClusterIntegration")){
      if(!found)throw new Error();
      var m=w.visitMethod(ACC_PRIVATE,"sendMirrorCommand",sig,null,null);
      Label a=new Label(),b=new Label(),c=new Label();
      m.visitCode();m.visitTryCatchBlock(a,b,c,"java/lang/Throwable");
      m.visitLabel(a);m.visitVarInsn(ALOAD,0);m.visitVarInsn(ALOAD,1);
      m.visitMethodInsn(INVOKESTATIC,name.substring(0,name.lastIndexOf('/')+1)+"MapSession","send","(L"+name+";Ljava/lang/String;)V",false);
      m.visitLabel(b);m.visitInsn(RETURN);m.visitLabel(c);m.visitInsn(POP);
      m.visitVarInsn(ALOAD,0);m.visitLdcInsn("MAP1: unavailable, original handler");m.visitMethodInsn(INVOKEVIRTUAL,name,"logCluster",sig,false);
      m.visitVarInsn(ALOAD,0);m.visitVarInsn(ALOAD,1);m.visitMethodInsn(INVOKEVIRTUAL,name,"mapSendReady",sig,false);
      m.visitInsn(RETURN);m.visitMaxs(0,0);m.visitEnd();
     }super.visitEnd();
    }
   },ClassReader.SKIP_FRAMES);
   Files.write(Path.of(f),w.toByteArray());
  }
 }
}
