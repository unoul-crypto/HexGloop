package com.samsthenerd.hexgloop.casting.mishapprotection;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import java.util.ArrayList;
import java.util.List;

import com.samsthenerd.hexgloop.compat.moreIotas.MoreIotasMaybeIotas;

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction;
import at.petrak.hexcasting.api.casting.iota.Iota;
import dev.architectury.platform.Platform;
import net.minecraft.text.Text;

public class OpRevealLastMishap implements ConstMediaAction {
   private boolean revealOrString;

   public OpRevealLastMishap(boolean revealOrString) {
      this.revealOrString = revealOrString;
   }

   @Override
   public List<Iota> execute(List<? extends Iota> args, CastingEnvironment ctx){
      Text mishapText = ((IMishapStorage)(Object)ctx).getLastMishap();
      Text wrapperText = Text.translatable("hexgloop.mishap.catch_wrapper" + (mishapText == null ? ".none" : ""), mishapText);
      List<Iota> result = new ArrayList<>();
      if(revealOrString){
         ctx.getCaster().sendMessageToClient(wrapperText, false);
      } else if(Platform.isModLoaded("moreiotas")){
         result.add(MoreIotasMaybeIotas.makeStringIota(wrapperText.getString()));
      }
      return result;
   }

   public long getMediaCost(){
      return 0;
   }

   public int getArgc(){
      return 0;
   }

}
