/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.watabou.noosa.audio.Sample;

/**
 * 失败画面的「继续」按钮：效果对齐祝福过的重生十字架 —— 原地满状态复活
 * （1/4 最大生命、清除负面状态、短暂无敌），不掉落背包、不重开楼层、不提交排名。
 *
 * 实现上在 Hero.die() 里提前拦下死亡，避免 super.die() 销毁英雄、reallyDie()
 * 掉落背包并删档；借用 WndResurrect.instance 这个原版标记让 saveAll / fail
 * 知道"这局还没结束"。
 */
public class MODContinue {

	/** 当前是否正处于「已失败、等待继续」状态 */
	public static boolean pending = false;

	/** 玩家放弃这局（重开 / 回主菜单）时清理，避免留下死人存档 */
	public static void cancel(){
		pending = false;
		WndResurrect.instance = null;
		GameScene.clearModGameOver();
	}

	public static void revive(){
		Hero hero = Dungeon.hero;
		// 不依赖 pending：读档回到「已失败」的局时静态标记会丢失，
		// 但只要英雄对象还在（die 被拦截过、没走 reallyDie），就能原地复活。
		if (hero == null) return;

		// 与 Hero.die() 里祝福十字架分支一致
		hero.HP = hero.HT / 4;
		PotionOfHealing.cure(hero);
		Buff.prolong(hero, Invulnerability.class, Invulnerability.DURATION);

		SpellSprite.show(hero, SpellSprite.ANKH);
		GameScene.flash(0x80FFFF40);
		Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
		GLog.w(Messages.get(hero, "revive"));

		hero.interrupt();

		cancel();
		Dungeon.observe();
		GameScene.wakeActorThread();
	}
}
