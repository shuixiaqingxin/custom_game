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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * 铲子：在英雄相邻一格的可挖地板或水面上挖一下，随机获得一件物品。
 * 地板会被变成当前楼层的水面；已经是水面的格子保持水面，可以反复挖。
 *
 * 地形改动直接调用 Level.setCellToWater()，与「喷泉陷阱 / 水之酿」同源，
 * 会同步更新 water[]、passable[] 等标志并重绘当前层的水面贴图。
 * 水面分支不改动地形，因此同一格可以无限次产出，不再有「单格只产出一次」的限制。
 */
public class Shovel extends Item {

	private static final String AC_DIG = "DIG";
	private static final float TIME_TO_DIG = 1f;

	{
		image = ItemSpriteSheet.SHOVEL;

		// 常驻工具，一局只存在一个；value() 保持 0，不会被自己的出售界面卖掉
		unique = true;
		usesTargeting = true;

		defaultAction = AC_DIG;
	}

	private Hero digger;

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_DIG );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if ( action.equals( AC_DIG ) ) {
			digger = hero;
			GameScene.selectCell( targeter );
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	private final CellSelector.Listener targeter = new CellSelector.Listener() {

		@Override
		public void onSelect( Integer cell ) {

			if ( cell == null || digger == null ) return;

			// 只能挖英雄正相邻的一格（8 邻域，Chebyshev 距离 1），不含自己脚下
			if ( !Dungeon.level.adjacent( digger.pos, cell ) ) {
				GLog.w( Messages.get( Shovel.class, "too_far" ) );
				return;
			}

			// 有角色站着的格子不挖，避免把水直接灌到怪物/ NPC 脚下
			if ( Actor.findChar( cell ) != null ) {
				GLog.w( Messages.get( Shovel.class, "occupied" ) );
				return;
			}

			// 已经是水面的格子直接放行：地形保持水面，不再调用 setCellToWater，
			// 因此同一格可以反复挖、一直刷下去（刷完仍是水面）。
			// 其余交给原版逻辑判断：只允许 EMPTY / GRASS / EMBERS / EMPTY_SP /
			// HIGH_GRASS / FURROWED_GRASS / EMPTY_DECO 这类「地板」，
			// 墙、门、陷阱、楼梯、水井、自定义贴图不允许的格子都会返回 false
			int terrain = Dungeon.level.map[cell];
			if ( terrain != Terrain.WATER && !Dungeon.level.setCellToWater( false, cell ) ) {
				GLog.w( Messages.get( Shovel.class, "no_ground" ) );
				return;
			}

			// 挖掉草/植物，熄灭该格的火，别让水面留着这些残留
			if ( Dungeon.level.plants.get( cell ) != null ) {
				Dungeon.level.uproot( cell );
			}
			Fire fire = (Fire) Dungeon.level.blobs.get( Fire.class );
			if ( fire != null ) fire.clear( cell );

			// 随机一件物品。每次挖都从全局序列取一个全新 long 做种子，
			// 单独开一个隔离生成器：既不让物品生成消耗关卡后续随机数，
			// 也避免「同一格固定种子 -> 永远产出同一件物品」让反复刷失去意义。
			Item reward;
			long digSeed = Random.Long();
			Random.pushGenerator( digSeed );
			try {
				reward = Generator.randomUsingDefaults();
			} finally {
				Random.popGenerator();
			}
			if ( reward == null ) reward = new Gold( 10 );

			Splash.at( cell, 0x5bc1e3, 20 );
			Sample.INSTANCE.play( Assets.Sounds.MINE );
			Sample.INSTANCE.play( Assets.Sounds.WATER );
			digger.sprite.operate( cell );
			GLog.i( Messages.get( Shovel.class, "dug", reward.title() ) );

			// doPickUp 会正确处理金币入账、物品进背包与拾取动画；
			// 背包满时掉在脚下。两种情况都恰好消耗一个回合。
			if ( !reward.doPickUp( digger ) ) {
				Dungeon.level.drop( reward, digger.pos );
				digger.spendAndNext( TIME_TO_DIG );
			}

			Catalog.countUse( getClass() );
		}

		@Override
		public String prompt() {
			return Messages.get( Shovel.class, "prompt" );
		}
	};
}
